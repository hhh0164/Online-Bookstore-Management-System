USE bookstore;

DROP PROCEDURE IF EXISTS sp_add_stock;
DELIMITER //
CREATE PROCEDURE sp_add_stock(
  IN p_book_id BIGINT,
  IN p_qty INT
)
BEGIN
  IF p_qty IS NULL OR p_qty <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'quantity must be positive';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM book WHERE book_id = p_book_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'book not found';
  END IF;
  INSERT INTO inventory (book_id, stock_qty, safety_stock)
  VALUES (p_book_id, p_qty, 5)
  ON DUPLICATE KEY UPDATE stock_qty = stock_qty + p_qty;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_deduct_stock;
DELIMITER //
CREATE PROCEDURE sp_deduct_stock(
  IN p_book_id BIGINT,
  IN p_qty INT
)
BEGIN
  DECLARE v_rows INT;
  IF p_qty IS NULL OR p_qty <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'quantity must be positive';
  END IF;
  UPDATE inventory
  SET stock_qty = stock_qty - p_qty
  WHERE book_id = p_book_id AND stock_qty >= p_qty;
  SET v_rows = ROW_COUNT();
  IF v_rows = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'stock not enough';
  END IF;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_register_shortage;
DELIMITER //
CREATE PROCEDURE sp_register_shortage(
  IN p_book_id BIGINT,
  IN p_customer_id BIGINT,
  IN p_source ENUM('MANUAL','LOW_STOCK','CUSTOMER'),
  IN p_quantity INT,
  IN p_note VARCHAR(500),
  OUT p_shortage_id BIGINT
)
BEGIN
  DECLARE v_open_id BIGINT;
  IF NOT EXISTS (SELECT 1 FROM book WHERE book_id = p_book_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'book not found';
  END IF;
  IF p_quantity IS NULL OR p_quantity <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'quantity must be positive';
  END IF;
  IF p_customer_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM customer WHERE customer_id = p_customer_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'customer not found';
  END IF;
  SELECT shortage_id INTO v_open_id
  FROM shortage_request
  WHERE book_id = p_book_id AND status = 'OPEN'
  LIMIT 1;
  IF v_open_id IS NOT NULL THEN
    UPDATE shortage_request
    SET quantity = quantity + p_quantity,
        note = CONCAT(IFNULL(note, ''), IF(p_note IS NULL, '', CONCAT(' | ', p_note)))
    WHERE shortage_id = v_open_id;
    SET p_shortage_id = v_open_id;
  ELSE
    INSERT INTO shortage_request (book_id, customer_id, source, quantity, note)
    VALUES (p_book_id, p_customer_id, p_source, p_quantity, p_note);
    SET p_shortage_id = LAST_INSERT_ID();
  END IF;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_generate_shortage_from_low_stock;
DELIMITER //
CREATE PROCEDURE sp_generate_shortage_from_low_stock()
BEGIN
  DECLARE done INT DEFAULT 0;
  DECLARE v_book_id BIGINT;
  DECLARE v_qty INT;
  DECLARE cur CURSOR FOR
    SELECT book_id, shortage_qty FROM v_stock_alert;
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
  OPEN cur;
  read_loop: LOOP
    FETCH cur INTO v_book_id, v_qty;
    IF done = 1 THEN
      LEAVE read_loop;
    END IF;
    IF NOT EXISTS (
      SELECT 1 FROM shortage_request WHERE book_id = v_book_id AND status = 'OPEN'
    ) THEN
      INSERT INTO shortage_request (book_id, customer_id, source, quantity, note)
      VALUES (v_book_id, NULL, 'LOW_STOCK', v_qty, 'auto from low stock scan');
    END IF;
  END LOOP;
  CLOSE cur;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_create_purchase_order;
DELIMITER //
CREATE PROCEDURE sp_create_purchase_order(
  IN p_supplier_id BIGINT,
  IN p_expected_date DATE,
  IN p_note VARCHAR(500),
  IN p_items_json JSON,
  OUT p_po_id BIGINT
)
BEGIN
  DECLARE v_po_no VARCHAR(30);
  DECLARE v_total DECIMAL(12,2) DEFAULT 0;
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_n INT;
  DECLARE v_book_id BIGINT;
  DECLARE v_qty INT;
  DECLARE v_price DECIMAL(10,2);
  DECLARE v_shortage_json JSON;
  DECLARE v_shortage_id BIGINT;
  IF NOT EXISTS (SELECT 1 FROM supplier WHERE supplier_id = p_supplier_id AND status = 'ACTIVE') THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'supplier not found or inactive';
  END IF;
  IF p_items_json IS NULL OR JSON_TYPE(p_items_json) <> 'ARRAY' OR JSON_LENGTH(p_items_json) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'items json must be non-empty array';
  END IF;
  SET v_po_no = CONCAT('PO', DATE_FORMAT(NOW(), '%Y%m%d'),
    LPAD(IFNULL((SELECT COUNT(*) + 1 FROM purchase_order po WHERE DATE(po.order_date) = CURDATE()), 1), 4, '0'));
  INSERT INTO purchase_order (po_no, supplier_id, expected_date, note)
  VALUES (v_po_no, p_supplier_id, p_expected_date, p_note);
  SET p_po_id = LAST_INSERT_ID();
  SET v_n = JSON_LENGTH(p_items_json);
  WHILE v_i < v_n DO
    SET v_book_id = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].book_id')));
    SET v_qty = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].quantity')));
    SET v_price = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].unit_price')));
    SET v_shortage_json = JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].shortage_id'));
    IF v_shortage_json IS NULL OR JSON_TYPE(v_shortage_json) = 'NULL' THEN
      SET v_shortage_id = NULL;
    ELSE
      SET v_shortage_id = CAST(JSON_UNQUOTE(v_shortage_json) AS UNSIGNED);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM book WHERE book_id = v_book_id) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'book not found in po items';
    END IF;
    INSERT INTO purchase_order_item (po_id, book_id, quantity, unit_price)
    VALUES (p_po_id, v_book_id, v_qty, v_price);
    SET v_total = v_total + v_qty * v_price;
    IF v_shortage_id IS NOT NULL THEN
      UPDATE shortage_request
      SET purchase_order_id = p_po_id, status = 'ORDERED'
      WHERE shortage_id = v_shortage_id AND status = 'OPEN';
    END IF;
    SET v_i = v_i + 1;
  END WHILE;
  UPDATE purchase_order SET total_amount = v_total WHERE po_id = p_po_id;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_receive_purchase;
DELIMITER //
CREATE PROCEDURE sp_receive_purchase(
  IN p_po_id BIGINT,
  IN p_items_json JSON,
  OUT p_receipt_id BIGINT
)
BEGIN
  DECLARE v_receipt_no VARCHAR(30);
  DECLARE v_po_status VARCHAR(30);
  DECLARE v_i INT DEFAULT 0;
  DECLARE v_n INT;
  DECLARE v_po_item_id BIGINT;
  DECLARE v_qty INT;
  DECLARE v_book_id BIGINT;
  DECLARE v_order_qty INT;
  DECLARE v_received INT;
  DECLARE v_all_received TINYINT DEFAULT 1;
  SELECT status INTO v_po_status FROM purchase_order WHERE po_id = p_po_id;
  IF v_po_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'purchase order not found';
  END IF;
  IF v_po_status IN ('CANCELLED', 'RECEIVED') THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'purchase order status invalid for receive';
  END IF;
  IF p_items_json IS NULL OR JSON_TYPE(p_items_json) <> 'ARRAY' OR JSON_LENGTH(p_items_json) = 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'items json must be non-empty array';
  END IF;
  SET v_receipt_no = CONCAT('RC', DATE_FORMAT(NOW(), '%Y%m%d'),
    LPAD(IFNULL((SELECT COUNT(*) + 1 FROM purchase_receipt pr WHERE DATE(pr.receive_date) = CURDATE()), 1), 4, '0'));
  INSERT INTO purchase_receipt (receipt_no, po_id) VALUES (v_receipt_no, p_po_id);
  SET p_receipt_id = LAST_INSERT_ID();
  SET v_n = JSON_LENGTH(p_items_json);
  WHILE v_i < v_n DO
    SET v_po_item_id = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].po_item_id')));
    SET v_qty = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_i, '].quantity')));
    SELECT book_id, quantity, received_qty INTO v_book_id, v_order_qty, v_received
    FROM purchase_order_item
    WHERE po_item_id = v_po_item_id AND po_id = p_po_id;
    IF v_book_id IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'po item not found';
    END IF;
    IF v_received + v_qty > v_order_qty THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'receive quantity exceeds po line';
    END IF;
    INSERT INTO purchase_receipt_item (receipt_id, po_item_id, book_id, quantity)
    VALUES (p_receipt_id, v_po_item_id, v_book_id, v_qty);
    UPDATE purchase_order_item
    SET received_qty = received_qty + v_qty
    WHERE po_item_id = v_po_item_id;
    CALL sp_add_stock(v_book_id, v_qty);
    SET v_i = v_i + 1;
  END WHILE;
  SELECT COUNT(*) = 0 INTO v_all_received
  FROM purchase_order_item
  WHERE po_id = p_po_id AND received_qty < quantity;
  IF v_all_received THEN
    UPDATE purchase_order SET status = 'RECEIVED' WHERE po_id = p_po_id;
    UPDATE shortage_request
    SET status = 'FULFILLED'
    WHERE purchase_order_id = p_po_id AND status = 'ORDERED';
  ELSE
    UPDATE purchase_order SET status = 'PARTIAL_RECEIVED' WHERE po_id = p_po_id;
  END IF;
END//
DELIMITER ;