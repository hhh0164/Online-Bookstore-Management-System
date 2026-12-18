USE bookstore;

CREATE TABLE publisher (
  publisher_id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  contact_name VARCHAR(50) NULL,
  phone VARCHAR(30) NULL,
  email VARCHAR(100) NULL,
  address VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (publisher_id),
  UNIQUE KEY uk_publisher_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE author (
  author_id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  bio VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (author_id),
  KEY idx_author_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE series (
  series_id BIGINT NOT NULL AUTO_INCREMENT,
  series_name VARCHAR(100) NOT NULL,
  description VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (series_id),
  UNIQUE KEY uk_series_name (series_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE keyword (
  keyword_id BIGINT NOT NULL AUTO_INCREMENT,
  word VARCHAR(50) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (keyword_id),
  UNIQUE KEY uk_keyword_word (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE book (
  book_id BIGINT NOT NULL AUTO_INCREMENT,
  isbn VARCHAR(20) NOT NULL,
  title VARCHAR(200) NOT NULL,
  publisher_id BIGINT NOT NULL,
  series_id BIGINT NULL,
  price DECIMAL(10,2) NOT NULL,
  publish_date DATE NULL,
  catalog TEXT NULL,
  cover_url VARCHAR(255) NULL,
  description VARCHAR(1000) NULL,
  status ENUM('ON_SALE','OFF_SALE') NOT NULL DEFAULT 'ON_SALE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (book_id),
  UNIQUE KEY uk_book_isbn (isbn),
  KEY idx_book_title (title),
  KEY idx_book_publisher (publisher_id),
  KEY idx_book_series (series_id),
  KEY idx_book_status (status),
  CONSTRAINT fk_book_publisher FOREIGN KEY (publisher_id) REFERENCES publisher (publisher_id),
  CONSTRAINT fk_book_series FOREIGN KEY (series_id) REFERENCES series (series_id),
  CONSTRAINT chk_book_price CHECK (price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE book_author (
  book_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  author_order TINYINT NOT NULL,
  PRIMARY KEY (book_id, author_order),
  UNIQUE KEY uk_book_author (book_id, author_id),
  KEY idx_book_author_author (author_id),
  CONSTRAINT fk_ba_book FOREIGN KEY (book_id) REFERENCES book (book_id) ON DELETE CASCADE,
  CONSTRAINT fk_ba_author FOREIGN KEY (author_id) REFERENCES author (author_id),
  CONSTRAINT chk_author_order CHECK (author_order BETWEEN 1 AND 4)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE book_keyword (
  book_id BIGINT NOT NULL,
  keyword_id BIGINT NOT NULL,
  PRIMARY KEY (book_id, keyword_id),
  KEY idx_book_keyword_keyword (keyword_id),
  CONSTRAINT fk_bk_book FOREIGN KEY (book_id) REFERENCES book (book_id) ON DELETE CASCADE,
  CONSTRAINT fk_bk_keyword FOREIGN KEY (keyword_id) REFERENCES keyword (keyword_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE supplier (
  supplier_id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  contact_name VARCHAR(50) NULL,
  phone VARCHAR(30) NULL,
  email VARCHAR(100) NULL,
  address VARCHAR(255) NULL,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (supplier_id),
  UNIQUE KEY uk_supplier_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE supplier_book (
  supplier_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  supply_price DECIMAL(10,2) NOT NULL,
  lead_time_days INT NOT NULL DEFAULT 0,
  min_order_qty INT NOT NULL DEFAULT 1,
  available TINYINT(1) NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (supplier_id, book_id),
  KEY idx_supplier_book_book (book_id),
  CONSTRAINT fk_sb_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id) ON DELETE CASCADE,
  CONSTRAINT fk_sb_book FOREIGN KEY (book_id) REFERENCES book (book_id) ON DELETE CASCADE,
  CONSTRAINT chk_supply_price CHECK (supply_price >= 0),
  CONSTRAINT chk_lead_time CHECK (lead_time_days >= 0),
  CONSTRAINT chk_min_order_qty CHECK (min_order_qty > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE inventory (
  book_id BIGINT NOT NULL,
  stock_qty INT NOT NULL DEFAULT 0,
  safety_stock INT NOT NULL DEFAULT 5,
  location VARCHAR(50) NULL,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (book_id),
  KEY idx_inventory_stock (stock_qty),
  CONSTRAINT fk_inv_book FOREIGN KEY (book_id) REFERENCES book (book_id) ON DELETE CASCADE,
  CONSTRAINT chk_stock_qty CHECK (stock_qty >= 0),
  CONSTRAINT chk_safety_stock CHECK (safety_stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE credit_level (
  level_id TINYINT NOT NULL,
  level_name VARCHAR(20) NOT NULL,
  discount_rate DECIMAL(5,4) NOT NULL,
  can_overdraft TINYINT(1) NOT NULL DEFAULT 0,
  overdraft_limit DECIMAL(12,2) NULL,
  description VARCHAR(255) NULL,
  PRIMARY KEY (level_id),
  CONSTRAINT chk_discount_rate CHECK (discount_rate BETWEEN 0 AND 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE staff (
  staff_id BIGINT NOT NULL AUTO_INCREMENT,
  login_id VARCHAR(50) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  name VARCHAR(50) NOT NULL,
  role ENUM('ADMIN','CLERK') NOT NULL DEFAULT 'CLERK',
  status TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (staff_id),
  UNIQUE KEY uk_staff_login (login_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE customer (
  customer_id BIGINT NOT NULL AUTO_INCREMENT,
  login_id VARCHAR(50) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  name VARCHAR(50) NOT NULL,
  address VARCHAR(255) NULL,
  phone VARCHAR(30) NULL,
  email VARCHAR(100) NULL,
  balance DECIMAL(12,2) NOT NULL DEFAULT 0,
  credit_level_id TINYINT NOT NULL DEFAULT 1,
  status ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (customer_id),
  UNIQUE KEY uk_customer_login (login_id),
  KEY idx_customer_name (name),
  KEY idx_customer_phone (phone),
  KEY idx_customer_credit (credit_level_id),
  CONSTRAINT fk_customer_credit FOREIGN KEY (credit_level_id) REFERENCES credit_level (level_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_order (
  po_id BIGINT NOT NULL AUTO_INCREMENT,
  po_no VARCHAR(30) NOT NULL,
  supplier_id BIGINT NOT NULL,
  order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expected_date DATE NULL,
  status ENUM('CREATED','PARTIAL_RECEIVED','RECEIVED','CANCELLED') NOT NULL DEFAULT 'CREATED',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  note VARCHAR(500) NULL,
  PRIMARY KEY (po_id),
  UNIQUE KEY uk_po_no (po_no),
  KEY idx_po_supplier_date (supplier_id, order_date),
  KEY idx_po_status (status),
  CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id),
  CONSTRAINT chk_po_total CHECK (total_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_order_item (
  po_item_id BIGINT NOT NULL AUTO_INCREMENT,
  po_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  received_qty INT NOT NULL DEFAULT 0,
  amount DECIMAL(12,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
  PRIMARY KEY (po_item_id),
  UNIQUE KEY uk_po_book (po_id, book_id),
  KEY idx_po_item_book (book_id),
  CONSTRAINT fk_poi_po FOREIGN KEY (po_id) REFERENCES purchase_order (po_id) ON DELETE CASCADE,
  CONSTRAINT fk_poi_book FOREIGN KEY (book_id) REFERENCES book (book_id),
  CONSTRAINT chk_poi_qty CHECK (quantity > 0),
  CONSTRAINT chk_poi_price CHECK (unit_price >= 0),
  CONSTRAINT chk_poi_received CHECK (received_qty >= 0 AND received_qty <= quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE shortage_request (
  shortage_id BIGINT NOT NULL AUTO_INCREMENT,
  book_id BIGINT NOT NULL,
  customer_id BIGINT NULL,
  source ENUM('MANUAL','LOW_STOCK','CUSTOMER') NOT NULL,
  quantity INT NOT NULL,
  request_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status ENUM('OPEN','ORDERED','FULFILLED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  purchase_order_id BIGINT NULL,
  note VARCHAR(500) NULL,
  PRIMARY KEY (shortage_id),
  KEY idx_shortage_book_status (book_id, status),
  KEY idx_shortage_status (status),
  KEY idx_shortage_customer (customer_id),
  CONSTRAINT fk_shortage_book FOREIGN KEY (book_id) REFERENCES book (book_id),
  CONSTRAINT fk_shortage_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT fk_shortage_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (po_id),
  CONSTRAINT chk_shortage_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_receipt (
  receipt_id BIGINT NOT NULL AUTO_INCREMENT,
  receipt_no VARCHAR(30) NOT NULL,
  po_id BIGINT NOT NULL,
  receive_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  note VARCHAR(500) NULL,
  PRIMARY KEY (receipt_id),
  UNIQUE KEY uk_receipt_no (receipt_no),
  KEY idx_receipt_po (po_id),
  CONSTRAINT fk_receipt_po FOREIGN KEY (po_id) REFERENCES purchase_order (po_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_receipt_item (
  receipt_item_id BIGINT NOT NULL AUTO_INCREMENT,
  receipt_id BIGINT NOT NULL,
  po_item_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  PRIMARY KEY (receipt_item_id),
  UNIQUE KEY uk_receipt_po_item (receipt_id, po_item_id),
  KEY idx_receipt_item_book (book_id),
  CONSTRAINT fk_pri_receipt FOREIGN KEY (receipt_id) REFERENCES purchase_receipt (receipt_id) ON DELETE CASCADE,
  CONSTRAINT fk_pri_poi FOREIGN KEY (po_item_id) REFERENCES purchase_order_item (po_item_id),
  CONSTRAINT fk_pri_book FOREIGN KEY (book_id) REFERENCES book (book_id),
  CONSTRAINT chk_pri_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE orders (
  order_id BIGINT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(30) NOT NULL,
  customer_id BIGINT NOT NULL,
  order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status ENUM('CREATED','PARTIAL_SHIPPED','SHIPPED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'CREATED',
  payment_status ENUM('UNPAID','PAID','REFUNDED') NOT NULL DEFAULT 'UNPAID',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  payable_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  ship_address VARCHAR(255) NOT NULL,
  contact_name VARCHAR(50) NULL,
  contact_phone VARCHAR(30) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_orders_customer_date (customer_id, order_date),
  KEY idx_orders_status (status),
  KEY idx_orders_date (order_date),
  CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT chk_payable_amount CHECK (payable_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE order_item (
  order_item_id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  discount_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000,
  amount DECIMAL(12,2) GENERATED ALWAYS AS (ROUND(quantity * unit_price * discount_rate, 2)) STORED,
  shipped_qty INT NOT NULL DEFAULT 0,
  PRIMARY KEY (order_item_id),
  UNIQUE KEY uk_order_book (order_id, book_id),
  KEY idx_order_item_book (book_id),
  CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE,
  CONSTRAINT fk_oi_book FOREIGN KEY (book_id) REFERENCES book (book_id),
  CONSTRAINT chk_oi_qty CHECK (quantity > 0),
  CONSTRAINT chk_oi_price CHECK (unit_price >= 0),
  CONSTRAINT chk_oi_shipped CHECK (shipped_qty >= 0 AND shipped_qty <= quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE shipment (
  shipment_id BIGINT NOT NULL AUTO_INCREMENT,
  shipment_no VARCHAR(30) NOT NULL,
  order_id BIGINT NOT NULL,
  ship_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  carrier VARCHAR(50) NULL,
  tracking_no VARCHAR(50) NULL,
  status ENUM('SHIPPED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'SHIPPED',
  operator_staff_id BIGINT NULL,
  note VARCHAR(500) NULL,
  PRIMARY KEY (shipment_id),
  UNIQUE KEY uk_shipment_no (shipment_no),
  KEY idx_shipment_order (order_id),
  KEY idx_shipment_tracking (tracking_no),
  CONSTRAINT fk_shipment_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
  CONSTRAINT fk_shipment_staff FOREIGN KEY (operator_staff_id) REFERENCES staff (staff_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE shipment_item (
  shipment_item_id BIGINT NOT NULL AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  order_item_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  PRIMARY KEY (shipment_item_id),
  UNIQUE KEY uk_shipment_order_item (shipment_id, order_item_id),
  KEY idx_shipment_item_oi (order_item_id),
  CONSTRAINT fk_si_shipment FOREIGN KEY (shipment_id) REFERENCES shipment (shipment_id) ON DELETE CASCADE,
  CONSTRAINT fk_si_order_item FOREIGN KEY (order_item_id) REFERENCES order_item (order_item_id),
  CONSTRAINT chk_si_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE account_transaction (
  txn_id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  txn_type ENUM('RECHARGE','PAYMENT','REFUND','ADJUST') NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  balance_after DECIMAL(12,2) NOT NULL,
  order_id BIGINT NULL,
  operator_staff_id BIGINT NULL,
  txn_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  note VARCHAR(255) NULL,
  PRIMARY KEY (txn_id),
  KEY idx_txn_customer_time (customer_id, txn_time),
  KEY idx_txn_order (order_id),
  CONSTRAINT fk_txn_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT fk_txn_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
  CONSTRAINT fk_txn_staff FOREIGN KEY (operator_staff_id) REFERENCES staff (staff_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE audit_log (
  log_id BIGINT NOT NULL AUTO_INCREMENT,
  staff_id BIGINT NULL,
  action VARCHAR(50) NOT NULL,
  target_type VARCHAR(50) NULL,
  target_id VARCHAR(50) NULL,
  detail TEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (log_id),
  KEY idx_audit_staff_time (staff_id, created_at),
  CONSTRAINT fk_audit_staff FOREIGN KEY (staff_id) REFERENCES staff (staff_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;