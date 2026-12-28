-- Stok ve Depo Yönetim Sistemi - Veritabanı Şeması

DROP TABLE IF EXISTS stock_alerts CASCADE;
DROP TABLE IF EXISTS stock_movements CASCADE;
DROP TABLE IF EXISTS stocks CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS suppliers CASCADE;
DROP TABLE IF EXISTS warehouses CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

-- 1. Roller Tablosu
CREATE TABLE roles (
    role_id   SERIAL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

-- 2. Kullanıcılar Tablosu
CREATE TABLE users (
    user_id    SERIAL PRIMARY KEY,
    first_name VARCHAR(60)  NOT NULL,
    last_name  VARCHAR(60)  NOT NULL,
    email      VARCHAR(120) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role_id    INT          NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (role_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 3. Kategoriler Tablosu
CREATE TABLE categories (
    category_id   SERIAL PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description   VARCHAR(255)
);

-- 4. Depolar Tablosu
CREATE TABLE warehouses (
    warehouse_id   SERIAL PRIMARY KEY,
    warehouse_name VARCHAR(120) NOT NULL UNIQUE,
    address        VARCHAR(255) NOT NULL,
    phone          VARCHAR(30)
);

-- 5. Tedarikçiler Tablosu
CREATE TABLE suppliers (
    supplier_id   SERIAL PRIMARY KEY,
    supplier_name VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(30)  NOT NULL,
    email         VARCHAR(120),
    address       VARCHAR(255)
);

-- 6. Ürünler Tablosu
CREATE TABLE products (
    product_id   SERIAL PRIMARY KEY,
    product_name VARCHAR(150)   NOT NULL,
    barcode      VARCHAR(64)    NOT NULL UNIQUE,
    description  VARCHAR(500),
    unit_price   NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    category_id  INT            NOT NULL,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 7. Stoklar Tablosu
CREATE TABLE stocks (
    stock_id      SERIAL PRIMARY KEY,
    product_id    INT       NOT NULL,
    warehouse_id  INT       NOT NULL,
    quantity      INT       NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    minimum_stock INT       NOT NULL DEFAULT 10 CHECK (minimum_stock >= 0),
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_stocks_product_warehouse UNIQUE (product_id, warehouse_id),
    CONSTRAINT fk_stocks_product FOREIGN KEY (product_id) REFERENCES products (product_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_stocks_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (warehouse_id)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- 8. Stok Hareketleri Tablosu
CREATE TABLE stock_movements (
    movement_id   SERIAL PRIMARY KEY,
    product_id    INT         NOT NULL,
    warehouse_id  INT         NOT NULL,
    user_id       INT         NOT NULL,
    supplier_id   INT,
    movement_type VARCHAR(10) NOT NULL CHECK (movement_type IN ('IN', 'OUT')),
    quantity      INT         NOT NULL CHECK (quantity > 0),
    note          VARCHAR(255),
    movement_date TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movements_product FOREIGN KEY (product_id) REFERENCES products (product_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_movements_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (warehouse_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_movements_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_movements_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
        ON UPDATE CASCADE ON DELETE SET NULL
);

-- 9. Minimum Stok Uyarıları Tablosu
CREATE TABLE stock_alerts (
    alert_id         SERIAL PRIMARY KEY,
    stock_id         INT          NOT NULL,
    product_id       INT          NOT NULL,
    warehouse_id     INT          NOT NULL,
    current_quantity INT          NOT NULL,
    minimum_stock    INT          NOT NULL,
    alert_message    VARCHAR(255) NOT NULL,
    is_resolved      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at      TIMESTAMP,
    CONSTRAINT fk_alerts_stock FOREIGN KEY (stock_id) REFERENCES stocks (stock_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_alerts_product FOREIGN KEY (product_id) REFERENCES products (product_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_alerts_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (warehouse_id)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- Arama ve raporlama performansı için indeksler
CREATE INDEX idx_products_name ON products (product_name);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_movements_date ON stock_movements (movement_date DESC);
CREATE INDEX idx_alerts_resolved ON stock_alerts (is_resolved);
