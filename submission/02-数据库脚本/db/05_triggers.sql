USE bookstore;

DROP TRIGGER IF EXISTS trg_book_author_max4;
DELIMITER //
CREATE TRIGGER trg_book_author_max4
BEFORE INSERT ON book_author
FOR EACH ROW
BEGIN
  DECLARE cnt INT;
  IF NEW.author_order < 1 OR NEW.author_order > 4 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'author_order must be between 1 and 4';
  END IF;
  SELECT COUNT(*) INTO cnt FROM book_author WHERE book_id = NEW.book_id;
  IF cnt >= 4 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A book can have at most 4 authors';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_book_author_max4_upd;
DELIMITER //
CREATE TRIGGER trg_book_author_max4_upd
BEFORE UPDATE ON book_author
FOR EACH ROW
BEGIN
  IF NEW.author_order < 1 OR NEW.author_order > 4 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'author_order must be between 1 and 4';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_book_keyword_max10;
DELIMITER //
CREATE TRIGGER trg_book_keyword_max10
BEFORE INSERT ON book_keyword
FOR EACH ROW
BEGIN
  DECLARE cnt INT;
  SELECT COUNT(*) INTO cnt FROM book_keyword WHERE book_id = NEW.book_id;
  IF cnt >= 10 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A book can have at most 10 keywords';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_inventory_nonnegative;
DELIMITER //
CREATE TRIGGER trg_inventory_nonnegative
BEFORE UPDATE ON inventory
FOR EACH ROW
BEGIN
  IF NEW.stock_qty < 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'stock_qty cannot be negative';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_shortage_no_duplicate_open;
DELIMITER //
CREATE TRIGGER trg_shortage_no_duplicate_open
BEFORE INSERT ON shortage_request
FOR EACH ROW
BEGIN
  DECLARE cnt INT;
  IF NEW.status = 'OPEN' THEN
    SELECT COUNT(*) INTO cnt
    FROM shortage_request
    WHERE book_id = NEW.book_id AND status = 'OPEN';
    IF cnt > 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'OPEN shortage already exists for this book';
    END IF;
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_supplier_book_price_nonnegative;
DELIMITER //
CREATE TRIGGER trg_supplier_book_price_nonnegative
BEFORE INSERT ON supplier_book
FOR EACH ROW
BEGIN
  IF NEW.supply_price < 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'supply_price cannot be negative';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_supplier_book_price_nonnegative_upd;
DELIMITER //
CREATE TRIGGER trg_supplier_book_price_nonnegative_upd
BEFORE UPDATE ON supplier_book
FOR EACH ROW
BEGIN
  IF NEW.supply_price < 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'supply_price cannot be negative';
  END IF;
END//
DELIMITER ;