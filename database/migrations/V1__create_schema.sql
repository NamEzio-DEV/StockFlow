-- V1: tao schema cho ung dung quan ly kho (MySQL 8.0.16+)

CREATE TABLE roles (
    role_id     INT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(30)  NOT NULL UNIQUE,
    description VARCHAR(200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    role_id       INT          NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    is_active     TINYINT(1)   NOT NULL DEFAULT 1,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description   VARCHAR(255),
    is_active     TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    category_id   INT           NOT NULL,
    sku           VARCHAR(30)   NOT NULL UNIQUE,
    product_name  VARCHAR(150)  NOT NULL,
    unit          VARCHAR(30)   NOT NULL,
    barcode       VARCHAR(50)   NULL UNIQUE,
    default_price DECIMAL(15,2) NOT NULL DEFAULT 0,
    min_stock     INT           NOT NULL DEFAULT 0,
    is_active     TINYINT(1)    NOT NULL DEFAULT 1,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT ck_products_price CHECK (default_price >= 0),
    CONSTRAINT ck_products_min CHECK (min_stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE suppliers (
    supplier_id   INT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(30)  NOT NULL UNIQUE,
    supplier_name VARCHAR(150) NOT NULL,
    phone         VARCHAR(20),
    email         VARCHAR(100),
    address       VARCHAR(255),
    is_active     TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE warehouses (
    warehouse_id   INT AUTO_INCREMENT PRIMARY KEY,
    warehouse_code VARCHAR(30)  NOT NULL UNIQUE,
    warehouse_name VARCHAR(150) NOT NULL,
    address        VARCHAR(255),
    is_active      TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
    transaction_code VARCHAR(30)  NOT NULL UNIQUE,
    transaction_type VARCHAR(10)  NOT NULL,
    transaction_date DATETIME     NOT NULL,
    warehouse_id     INT          NOT NULL,
    supplier_id      INT          NULL,
    recipient_name   VARCHAR(150) NULL,
    status           VARCHAR(15)  NOT NULL DEFAULT 'DRAFT',
    note             VARCHAR(500),
    created_by       INT          NOT NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at     DATETIME     NULL,
    cancelled_at     DATETIME     NULL,
    CONSTRAINT fk_tx_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    CONSTRAINT fk_tx_supplier  FOREIGN KEY (supplier_id)  REFERENCES suppliers(supplier_id),
    CONSTRAINT fk_tx_user      FOREIGN KEY (created_by)   REFERENCES users(user_id),
    CONSTRAINT ck_tx_type   CHECK (transaction_type IN ('IN','OUT','ADJUST')),
    CONSTRAINT ck_tx_status CHECK (status IN ('DRAFT','CONFIRMED','CANCELLED')),
    INDEX idx_tx_date (transaction_date),
    INDEX idx_tx_wh (warehouse_id),
    INDEX idx_tx_type_status (transaction_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_transaction_details (
    detail_id      INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id INT           NOT NULL,
    product_id     INT           NOT NULL,
    quantity       INT           NOT NULL,
    unit_price     DECIMAL(15,2) NOT NULL DEFAULT 0,
    line_note      VARCHAR(255),
    CONSTRAINT fk_txd_tx      FOREIGN KEY (transaction_id) REFERENCES stock_transactions(transaction_id) ON DELETE CASCADE,
    CONSTRAINT fk_txd_product FOREIGN KEY (product_id)     REFERENCES products(product_id),
    CONSTRAINT ck_txd_qty   CHECK (quantity <> 0),
    CONSTRAINT ck_txd_price CHECK (unit_price >= 0),
    INDEX idx_txd_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_balances (
    warehouse_id    INT      NOT NULL,
    product_id      INT      NOT NULL,
    quantity_on_hand INT     NOT NULL DEFAULT 0,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (warehouse_id, product_id),
    CONSTRAINT fk_sb_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    CONSTRAINT fk_sb_product   FOREIGN KEY (product_id)   REFERENCES products(product_id),
    CONSTRAINT ck_sb_qty CHECK (quantity_on_hand >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
