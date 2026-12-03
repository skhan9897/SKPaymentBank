-- V6__customer_id_and_credentials.sql: Centralized Customer ID & Login Authentication Fix

-- 1. Ensure UNIQUE constraint on customer_number
ALTER TABLE customers MODIFY customer_number VARCHAR(50) NOT NULL UNIQUE;

-- 2. Add password status and security audit columns
ALTER TABLE customers ADD COLUMN IF NOT EXISTS password_status VARCHAR(20) NOT NULL DEFAULT 'CREATED';
ALTER TABLE customers ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMP NULL;

-- 3. Update demo customer with banking-standard Customer ID SKB102938475610
UPDATE customers
SET customer_number = 'SKB102938475610',
    password_hash = '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym502.o7gQvG9581O29Z2m',
    status = 'ACTIVE',
    password_status = 'CREATED'
WHERE mobile = '9876543210';
