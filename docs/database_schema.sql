-- ShopSphere E-commerce Database Schema
-- Created by: Sandeep Dave
-- Date: September 2025
-- Version: 1.0.0

-- Set SQL mode and encoding
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET AUTOCOMMIT = 0;
START TRANSACTION;
SET time_zone = "+00:00";

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS shopsphere 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shopsphere;

-- ===============================
-- USERS TABLE
-- ===============================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    password VARCHAR(120) NOT NULL,
    phone_number VARCHAR(15),
    address TEXT,
    role ENUM('USER', 'ADMIN', 'MODERATOR') DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB;

-- ===============================
-- CATEGORIES TABLE
-- ===============================
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    image_url VARCHAR(500),
    parent_id BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_name (name),
    INDEX idx_parent_id (parent_id),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB;

-- ===============================
-- PRODUCTS TABLE
-- ===============================
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    discount_price DECIMAL(10,2) DEFAULT NULL,
    sku VARCHAR(100) NOT NULL UNIQUE,
    stock_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT DEFAULT 0,
    image_url VARCHAR(500),
    brand VARCHAR(100),
    specifications JSON,
    status ENUM('ACTIVE', 'INACTIVE', 'OUT_OF_STOCK', 'DISCONTINUED') DEFAULT 'ACTIVE',
    is_featured BOOLEAN DEFAULT FALSE,
    rating DECIMAL(3,2) DEFAULT 0.00,
    review_count INT DEFAULT 0,
    category_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_name (name),
    INDEX idx_sku (sku),
    INDEX idx_category (category_id),
    INDEX idx_status (status),
    INDEX idx_price (price),
    INDEX idx_featured (is_featured)
) ENGINE=InnoDB;

-- ===============================
-- CARTS TABLE
-- ===============================
CREATE TABLE carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    total_amount DECIMAL(10,2) DEFAULT 0.00,
    total_items INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB;

-- ===============================
-- CART ITEMS TABLE
-- ===============================
CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_cart_product (cart_id, product_id),
    INDEX idx_cart_id (cart_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB;

-- ===============================
-- ORDERS TABLE
-- ===============================
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED') DEFAULT 'PENDING',
    total_amount DECIMAL(10,2) NOT NULL,
    tax_amount DECIMAL(10,2) DEFAULT 0.00,
    shipping_amount DECIMAL(10,2) DEFAULT 0.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    final_amount DECIMAL(10,2) GENERATED ALWAYS AS (total_amount + tax_amount + shipping_amount - discount_amount) STORED,
    payment_status ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED') DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    shipping_address TEXT NOT NULL,
    billing_address TEXT,
    notes TEXT,
    estimated_delivery_date DATE,
    delivered_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_order_number (order_number),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_payment_status (payment_status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB;

-- ===============================
-- ORDER ITEMS TABLE
-- ===============================
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_sku VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB;

-- ===============================
-- PAYMENTS TABLE
-- ===============================
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    transaction_id VARCHAR(100) UNIQUE,
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'UPI', 'WALLET', 'NET_BANKING', 'COD') NOT NULL,
    payment_gateway VARCHAR(50),
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'SUCCESS', 'FAILED', 'CANCELLED', 'REFUNDED') DEFAULT 'PENDING',
    gateway_response JSON,
    processed_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- ===============================
-- AUDIT LOG TABLE (for tracking changes)
-- ===============================
CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id BIGINT NOT NULL,
    action ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    old_values JSON,
    new_values JSON,
    user_id BIGINT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB;

-- ===============================
-- INSERT SAMPLE DATA
-- ===============================

-- Insert admin user (password: admin123)
INSERT INTO users (username, email, first_name, last_name, password, role, is_active, email_verified) VALUES
('admin', 'admin@shopsphere.com', 'Admin', 'User', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'ADMIN', TRUE, TRUE);

-- Insert sample categories
INSERT INTO categories (name, description, is_active, display_order) VALUES
('Electronics', 'Electronic devices and accessories', TRUE, 1),
('Clothing', 'Fashion and apparel', TRUE, 2),
('Books', 'Books and literature', TRUE, 3),
('Home & Garden', 'Home improvement and garden supplies', TRUE, 4),
('Sports & Fitness', 'Sports equipment and fitness gear', TRUE, 5);

-- Insert subcategories
INSERT INTO categories (name, description, parent_id, is_active, display_order) VALUES
('Smartphones', 'Mobile phones and accessories', 1, TRUE, 1),
('Laptops', 'Laptops and notebooks', 1, TRUE, 2),
('Mens Clothing', 'Clothing for men', 2, TRUE, 1),
('Womens Clothing', 'Clothing for women', 2, TRUE, 2);

-- Insert sample products
INSERT INTO products (name, description, price, sku, stock_quantity, category_id, brand, is_featured, status) VALUES
('iPhone 15 Pro', 'Latest Apple iPhone with advanced features', 99999.00, 'APL-IP15P-128', 50, 6, 'Apple', TRUE, 'ACTIVE'),
('Samsung Galaxy S24', 'Premium Android smartphone', 79999.00, 'SAM-GS24-256', 30, 6, 'Samsung', TRUE, 'ACTIVE'),
('MacBook Pro M3', 'Powerful laptop for professionals', 199999.00, 'APL-MBP-M3-512', 20, 7, 'Apple', TRUE, 'ACTIVE'),
('Dell XPS 13', 'Ultra-portable laptop', 89999.00, 'DEL-XPS13-512', 25, 7, 'Dell', FALSE, 'ACTIVE'),
('Nike Air Max', 'Comfortable running shoes', 8999.00, 'NIKE-AM-9', 100, 9, 'Nike', FALSE, 'ACTIVE');

COMMIT;

-- ===============================
-- CREATE VIEWS FOR REPORTING
-- ===============================

-- Product inventory view
CREATE VIEW product_inventory AS
SELECT 
    p.id,
    p.name,
    p.sku,
    p.stock_quantity,
    p.reserved_quantity,
    (p.stock_quantity - p.reserved_quantity) AS available_quantity,
    p.status,
    c.name AS category_name
FROM products p
LEFT JOIN categories c ON p.category_id = c.id;

-- Order summary view
CREATE VIEW order_summary AS
SELECT 
    o.id,
    o.order_number,
    CONCAT(u.first_name, ' ', u.last_name) AS customer_name,
    o.status,
    o.final_amount,
    o.payment_status,
    COUNT(oi.id) AS total_items,
    o.created_at
FROM orders o
JOIN users u ON o.user_id = u.id
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id;

-- User statistics view
CREATE VIEW user_statistics AS
SELECT 
    u.id,
    u.username,
    u.email,
    COUNT(o.id) AS total_orders,
    COALESCE(SUM(o.final_amount), 0) AS total_spent,
    u.created_at AS member_since
FROM users u
LEFT JOIN orders o ON u.id = o.user_id AND o.status = 'DELIVERED'
GROUP BY u.id;

-- Performance indexes for optimization
CREATE INDEX idx_products_price_range ON products(price, status);
CREATE INDEX idx_orders_date_range ON orders(created_at, status);
CREATE INDEX idx_order_items_product_stats ON order_items(product_id, quantity, total_price);

-- Set proper permissions (to be run by DBA)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON shopsphere.* TO 'shopsphere_user'@'localhost';
-- FLUSH PRIVILEGES;

SELECT 'ShopSphere database schema created successfully!' AS status;
