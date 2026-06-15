-- =====================================================================
--  Smart Pharmacy Management System - Database Setup
--  Run this ONCE in MySQL (Workbench or MySQL Command Line Client).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smart_pharmacy;
USE smart_pharmacy;

-- ---------------------------------------------------------------------
-- Drop existing tables (clean re-install). Order matters (FK children first).
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS bill_items;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS medicines;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- USERS
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,
    role      VARCHAR(20)  NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

INSERT INTO users (username, password, role, full_name) VALUES
('admin',      'admin123',  'ADMIN',      'System Administrator'),
('pharmacist', 'pharma123', 'PHARMACIST', 'Default Pharmacist');

-- ---------------------------------------------------------------------
-- MEDICINES
-- ---------------------------------------------------------------------
CREATE TABLE medicines (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(100)   NOT NULL,
    batch_number        VARCHAR(50),
    category            VARCHAR(50),
    manufacturer        VARCHAR(100),
    expiry_date         DATE,
    price               DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    quantity            INT            NOT NULL DEFAULT 0,
    low_stock_threshold INT            NOT NULL DEFAULT 10
);

INSERT INTO medicines (name, batch_number, category, manufacturer, expiry_date, price, quantity, low_stock_threshold) VALUES
('Napa 500mg',        'B1001', 'Tablet',  'Beximco Pharma',   '2027-03-31',  1.20, 200, 30),
('Seclo 20mg',        'B1002', 'Capsule', 'Square Pharma',    '2026-11-30',  3.50, 120, 25),
('Ace 500mg',         'B1003', 'Tablet',  'Square Pharma',    '2026-09-30',  1.10,  18, 20),
('Histacin',          'B1004', 'Tablet',  'The ACME Lab',     '2026-08-31',  0.80,  60, 15),
('Maxpro 20mg',       'B1005', 'Capsule', 'Renata Limited',   '2027-01-31',  6.00,  90, 20),
('Fexo 120mg',        'B1006', 'Tablet',  'Sanofi Aventis',   '2026-07-31',  8.00,   8, 10),
('Monas 10mg',        'B1007', 'Tablet',  'ACI Limited',      '2027-05-31', 12.50,  45, 15),
('Tusca Syrup',       'B1008', 'Syrup',   'Incepta Pharma',   '2026-10-31', 55.00,  22, 10);

-- ---------------------------------------------------------------------
-- BILLS
-- ---------------------------------------------------------------------
CREATE TABLE bills (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    bill_number    VARCHAR(50)   NOT NULL,
    customer_name  VARCHAR(100),
    customer_phone VARCHAR(30),
    subtotal       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    discount       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    payment_method VARCHAR(30),
    sold_by        INT,
    created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bills_user FOREIGN KEY (sold_by) REFERENCES users(id)
);

-- ---------------------------------------------------------------------
-- BILL ITEMS
-- ---------------------------------------------------------------------
CREATE TABLE bill_items (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    bill_id       INT           NOT NULL,
    medicine_id   INT,
    medicine_name VARCHAR(100),
    quantity      INT           NOT NULL DEFAULT 1,
    unit_price    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_price   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_items_bill FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Done. Verify:
-- ---------------------------------------------------------------------
SELECT 'Setup complete. Users:' AS info;
SELECT id, username, role FROM users;
SELECT 'Medicines loaded:' AS info;
SELECT COUNT(*) AS medicine_count FROM medicines;
