-- 交易域触发器（成员 B）
USE bookstore;

DROP TRIGGER IF EXISTS trg_order_item_total_ai;
DELIMITER //
CREATE TRIGGER trg_order_item_total_ai
AFTER INSERT ON order_item
FOR EACH ROW
BEGIN
  UPDATE orders o
  SET o.total_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) FROM order_item WHERE order_id = NEW.order_id),
      o.payable_amount = (SELECT IFNULL(SUM(amount), 0) FROM order_item WHERE order_id = NEW.order_id),
      o.discount_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) - IFNULL(SUM(amount), 0)
                           FROM order_item WHERE order_id = NEW.order_id)
  WHERE o.order_id = NEW.order_id;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_order_item_total_au;
DELIMITER //
CREATE TRIGGER trg_order_item_total_au
AFTER UPDATE ON order_item
FOR EACH ROW
BEGIN
  UPDATE orders o
  SET o.total_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) FROM order_item WHERE order_id = NEW.order_id),
      o.payable_amount = (SELECT IFNULL(SUM(amount), 0) FROM order_item WHERE order_id = NEW.order_id),
      o.discount_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) - IFNULL(SUM(amount), 0)
                           FROM order_item WHERE order_id = NEW.order_id)
  WHERE o.order_id = NEW.order_id;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_order_item_total_ad;
DELIMITER //
CREATE TRIGGER trg_order_item_total_ad
AFTER DELETE ON order_item
FOR EACH ROW
BEGIN
  UPDATE orders o
  SET o.total_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) FROM order_item WHERE order_id = OLD.order_id),
      o.payable_amount = (SELECT IFNULL(SUM(amount), 0) FROM order_item WHERE order_id = OLD.order_id),
      o.discount_amount = (SELECT IFNULL(SUM(quantity * unit_price), 0) - IFNULL(SUM(amount), 0)
                           FROM order_item WHERE order_id = OLD.order_id)
  WHERE o.order_id = OLD.order_id;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_customer_credit_limit;
DELIMITER //
CREATE TRIGGER trg_customer_credit_limit
BEFORE UPDATE ON customer
FOR EACH ROW
BEGIN
  DECLARE v_can TINYINT;
  DECLARE v_limit DECIMAL(12,2);
  IF NEW.balance < 0 THEN
    SELECT can_overdraft, overdraft_limit INTO v_can, v_limit
    FROM credit_level WHERE level_id = NEW.credit_level_id;
    IF v_can = 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'overdraft not allowed';
    END IF;
    IF v_limit IS NOT NULL AND ABS(NEW.balance) > v_limit THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'overdraft limit exceeded';
    END IF;
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_shipment_qty_check;
DELIMITER //
CREATE TRIGGER trg_shipment_qty_check
BEFORE INSERT ON shipment_item
FOR EACH ROW
BEGIN
  DECLARE v_qty INT;
  DECLARE v_shipped INT;
  SELECT quantity, shipped_qty INTO v_qty, v_shipped
  FROM order_item WHERE order_item_id = NEW.order_item_id;
  IF NEW.quantity > (v_qty - v_shipped) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'shipment quantity exceeds remaining';
  END IF;
END//
DELIMITER ;