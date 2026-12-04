-- 交易域存储过程（成员 B 主责；独立文件便于并行开发与联调）
USE bookstore;

DROP PROCEDURE IF EXISTS sp_register_customer;
DELIMITER //
CREATE PROCEDURE sp_register_customer(
  IN p_login_id VARCHAR(50),
  IN p_password_hash VARCHAR(100),
  IN p_name VARCHAR(50),
  IN p_address VARCHAR(255),
  IN p_phone VARCHAR(30),
  IN p_email VARCHAR(100),
  OUT p_customer_id BIGINT
)
BEGIN
  IF EXISTS (SELECT 1 FROM customer WHERE login_id = p_login_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'login id already exists';
  END IF;
  INSERT INTO customer (login_id, password_hash, name, address, phone, email)
  VALUES (p_login_id, p_password_hash, p_name, p_address, p_phone, p_email);
  SET p_customer_id = LAST_INSERT_ID();
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_recharge;
DELIMITER //
CREATE PROCEDURE sp_recharge(
  IN p_customer_id BIGINT,
  IN p_amount DECIMAL(12,2),
  IN p_operator_staff_id BIGINT,
  IN p_note VARCHAR(255)
)
BEGIN
  DECLARE v_balance DECIMAL(12,2);
  IF p_amount IS NULL OR p_amount <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'recharge amount must be positive';
  END IF;
  SELECT balance INTO v_balance FROM customer WHERE customer_id = p_customer_id FOR UPDATE;
  IF v_balance IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'customer not found';
  END IF;
  SET v_balance = v_balance + p_amount;
  UPDATE customer SET balance = v_balance WHERE customer_id = p_customer_id;
  INSERT INTO account_transaction (customer_id, txn_type, amount, balance_after, operator_staff_id, note)
  VALUES (p_customer_id, 'RECHARGE', p_amount, v_balance, p_operator_staff_id, p_note);
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_place_order;
DELIMITER //
CREATE PROCEDURE sp_place_order(
  IN p_customer_id BIGINT,
  IN p_ship_address VARCHAR(255),
  IN p_contact_name VARCHAR(50),
  IN p_contact_phone VARCHAR(30),
  IN p_items_json JSON,
  OUT p_order_id BIGINT
)
BEGIN
  DECLARE v_discount DECIMAL(5,4);
  DECLARE v_order_no VARCHAR(30);
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_n INT;
  DECLARE v_book_id BIGINT;
  DECLARE v_qty INT;
  DECLARE v_price DECIMAL(10,2);
  DECLARE v_stock INT;
  DECLARE v_short_id BIGINT;
  DECLARE v_status VARCHAR(20);
  SELECT c.status, cl.discount_rate INTO v_status, v_discount
  FROM customer c
  JOIN credit_level cl ON cl.level_id = c.credit_level_id
  WHERE c.customer_id = p_customer_id;
  IF v_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'customer not found';
  END IF;
  IF v_status <> 'ACTIVE' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'customer disabled';
  END IF;
  IF p_items_json IS NULL OR JSON_TYPE(p_items_json) <> 'ARRAY' OR JSON_LENGTH(p_items_json) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'items json must be non-empty array';
  END IF;
  SET v_order_no = CONCAT('SO', DATE_FORMAT(NOW(), '%Y%m%d'),
    LPAD(IFNULL((SELECT COUNT(*) + 1 FROM orders o WHERE DATE(o.order_date) = CURDATE()), 1), 4, '0'));
  INSERT INTO orders (order_no, customer_id, ship_address, contact_name, contact_phone)
  VALUES (v_order_no, p_customer_id, p_ship_address, p_contact_name, p_contact_phone);
  SET p_order_id = LAST_INSERT_ID();
  SET v_n = JSON_LENGTH(p_items_json);
  WHILE v_i < v_n DO
    SET v_book_id = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].book_id')));
    SET v_qty = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].quantity')));
    SELECT price, status INTO v_price, v_status FROM book WHERE book_id = v_book_id;
    IF v_price IS NULL OR v_status <> 'ON_SALE' THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'book not available';
    END IF;
    SELECT IFNULL(stock_qty, 0) INTO v_stock FROM inventory WHERE book_id = v_book_id;
    IF v_stock < v_qty THEN
      CALL sp_register_shortage(v_book_id, p_customer_id, 'CUSTOMER', v_qty - v_stock, 'from place_order', v_short_id);
    END IF;
    INSERT INTO order_item (order_id, book_id, quantity, unit_price, discount_rate)
    VALUES (p_order_id, v_book_id, v_qty, v_price, v_discount);
    SET v_i = v_i + 1;
  END WHILE;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_ship_order;
DELIMITER //
CREATE PROCEDURE sp_ship_order(
  IN p_order_id BIGINT,
  IN p_operator_staff_id BIGINT,
  IN p_carrier VARCHAR(50),
  IN p_tracking_no VARCHAR(50),
  OUT p_shipment_id BIGINT
)
BEGIN
  DECLARE v_customer_id BIGINT;
  DECLARE v_status VARCHAR(30);
  DECLARE v_payment VARCHAR(20);
  DECLARE v_payable DECIMAL(12,2);
  DECLARE v_balance DECIMAL(12,2);
  DECLARE v_can_od TINYINT;
  DECLARE v_limit DECIMAL(12,2);
  DECLARE v_ship_no VARCHAR(30);
  DECLARE v_done INT DEFAULT 0;
  DECLARE v_item_id BIGINT;
  DECLARE v_book_id BIGINT;
  DECLARE v_qty INT;
  DECLARE v_shipped INT;
  DECLARE cur CURSOR FOR
    SELECT order_item_id, book_id, quantity, shipped_qty
    FROM order_item WHERE order_id = p_order_id;
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

  SELECT customer_id, status, payment_status, payable_amount
  INTO v_customer_id, v_status, v_payment, v_payable
  FROM orders WHERE order_id = p_order_id FOR UPDATE;
  IF v_customer_id IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'order not found';
  END IF;
  IF v_status NOT IN ('CREATED', 'PARTIAL_SHIPPED') THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'order not shippable';
  END IF;

  IF v_payment = 'UNPAID' THEN
    SELECT c.balance, cl.can_overdraft, cl.overdraft_limit
    INTO v_balance, v_can_od, v_limit
    FROM customer c
    JOIN credit_level cl ON cl.level_id = c.credit_level_id
    WHERE c.customer_id = v_customer_id FOR UPDATE;
    IF v_balance < v_payable AND v_can_od = 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'credit limit exceeded';
    END IF;
    IF v_balance < v_payable AND v_can_od = 1 AND v_limit IS NOT NULL
       AND (v_payable - v_balance) > v_limit THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'credit limit exceeded';
    END IF;
    SET v_balance = v_balance - v_payable;
    UPDATE customer SET balance = v_balance WHERE customer_id = v_customer_id;
    INSERT INTO account_transaction (customer_id, txn_type, amount, balance_after, order_id, operator_staff_id, note)
    VALUES (v_customer_id, 'PAYMENT', -v_payable, v_balance, p_order_id, p_operator_staff_id, 'order payment');
    UPDATE orders SET payment_status = 'PAID' WHERE order_id = p_order_id;
  END IF;

  SET v_ship_no = CONCAT('SH', DATE_FORMAT(NOW(), '%Y%m%d'),
    LPAD(IFNULL((SELECT COUNT(*) + 1 FROM shipment s WHERE DATE(s.ship_date) = CURDATE()), 1), 4, '0'));
  INSERT INTO shipment (shipment_no, order_id, carrier, tracking_no, operator_staff_id)
  VALUES (v_ship_no, p_order_id, p_carrier, p_tracking_no, p_operator_staff_id);
  SET p_shipment_id = LAST_INSERT_ID();

  OPEN cur;
  ship_loop: LOOP
    FETCH cur INTO v_item_id, v_book_id, v_qty, v_shipped;
    IF v_done = 1 THEN
      LEAVE ship_loop;
    END IF;
    IF v_shipped >= v_qty THEN
      ITERATE ship_loop;
    END IF;
    CALL sp_deduct_stock(v_book_id, v_qty - v_shipped);
    INSERT INTO shipment_item (shipment_id, order_item_id, quantity)
    VALUES (p_shipment_id, v_item_id, v_qty - v_shipped);
    UPDATE order_item SET shipped_qty = v_qty WHERE order_item_id = v_item_id;
  END LOOP;
  CLOSE cur;

  UPDATE orders SET status = 'SHIPPED' WHERE order_id = p_order_id;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_cancel_order;
DELIMITER //
CREATE PROCEDURE sp_cancel_order(IN p_order_id BIGINT)
BEGIN
  DECLARE v_status VARCHAR(30);
  DECLARE v_payment VARCHAR(20);
  DECLARE v_customer_id BIGINT;
  DECLARE v_payable DECIMAL(12,2);
  DECLARE v_balance DECIMAL(12,2);
  SELECT status, payment_status, customer_id, payable_amount
  INTO v_status, v_payment, v_customer_id, v_payable
  FROM orders WHERE order_id = p_order_id FOR UPDATE;
  IF v_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'order not found';
  END IF;
  IF v_status IN ('SHIPPED', 'COMPLETED') THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'order already shipped';
  END IF;
  IF v_payment = 'PAID' THEN
    SELECT balance INTO v_balance FROM customer WHERE customer_id = v_customer_id FOR UPDATE;
    SET v_balance = v_balance + v_payable;
    UPDATE customer SET balance = v_balance WHERE customer_id = v_customer_id;
    INSERT INTO account_transaction (customer_id, txn_type, amount, balance_after, order_id, note)
    VALUES (v_customer_id, 'REFUND', v_payable, v_balance, p_order_id, 'order cancel refund');
    UPDATE orders SET payment_status = 'REFUNDED' WHERE order_id = p_order_id;
  END IF;
  UPDATE orders SET status = 'CANCELLED' WHERE order_id = p_order_id;
END//
DELIMITER ;