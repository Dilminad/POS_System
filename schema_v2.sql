-- ==========================================
-- Enterprise POS - Schema Expansion v2
-- Run this script in your MySQL Workbench
-- ==========================================

USE pos_db;

-- 1. Modify Users for Manager Role mapping
-- MySQL enums don't always need altering if it's stored as VARCHAR, but let's ensure the length is fine.
-- Currently user role is VARCHAR(20), so 'MANAGER' will fit perfectly.

-- 2. Modify Products to support Expiry & Low Stock
ALTER TABLE products 
ADD COLUMN min_stock_level INT DEFAULT 5 AFTER stock_quantity,
ADD COLUMN expiry_date DATE NULL AFTER min_stock_level;

-- 3. Create Customers Table (Phase 5 CRM)
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(100),
    loyalty_points INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Create Suppliers Table (Phase 5 Inventory)
CREATE TABLE IF NOT EXISTS suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Create Promotions/Coupons Table (Phase 7 Promos)
CREATE TABLE IF NOT EXISTS promotions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    valid_until DATE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. Link Orders to Customers (Optional Foreign Key)
ALTER TABLE orders
ADD COLUMN customer_id INT NULL AFTER user_id,
ADD CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL;
