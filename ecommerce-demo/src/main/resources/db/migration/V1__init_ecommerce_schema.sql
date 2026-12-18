-- ============================================================================
-- 1. Create and select the E-Commerce database
-- ============================================================================
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- ============================================================================
-- 2. Drop existing tables in dependency order for a clean reset
--    (Remove these DROP statements if running against live production data)
-- ============================================================================
DROP TABLE IF EXISTS merchant_orders;
DROP TABLE IF EXISTS products;

-- ============================================================================
-- 3. Create the products catalog table
--    Stores product metadata and local static asset paths (/images/...)
-- ============================================================================
CREATE TABLE products (
    id VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    image_url VARCHAR(255),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. Create the merchant_orders table
--    Clustered on AUTO_INCREMENT id so InnoDB physically stores records in
--    chronological insertion order, while merchant_transaction_reference is UNIQUE.
-- ============================================================================
CREATE TABLE merchant_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    merchant_transaction_reference VARCHAR(64) NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    txn_reference VARCHAR(100),
    provider_reference VARCHAR(100),
    order_status VARCHAR(30) NOT NULL,
    error_code VARCHAR(50),
    error_message VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_txn_ref (merchant_transaction_reference),
    KEY idx_merchant_orders_created_at (created_at),
    KEY idx_merchant_orders_user_id (user_id),
    CONSTRAINT fk_merchant_orders_product FOREIGN KEY (product_id) REFERENCES products (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. Seed initial storefront products mapped to src/main/resources/static/images/
-- ============================================================================
INSERT INTO products (id, name, description, price, currency, image_url) VALUES
    ('PROD-101', 'Wireless Noise-Cancelling Headphones', 'Over-ear Bluetooth headphones with 30-hour battery life.', 1.50, 'USD', '/images/headphones.jpg'),
    ('PROD-102', 'Mechanical Keychron Keyboard', 'Tactile hot-swappable RGB mechanical keyboard.', 2.00, 'USD', '/images/keyboard.jpg'),
    ('PROD-103', 'USB-C Multiport Hub', '7-in-1 aluminum adapter with HDMI and PD charging.', 1.00, 'USD', '/images/usb-hub.jpg');