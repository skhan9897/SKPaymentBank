-- V9__complete_banking_ecosystem.sql: Complete Enterprise Banking Ecosystem Schema

-- 1. Branches Table
CREATE TABLE IF NOT EXISTS branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_code VARCHAR(20) NOT NULL UNIQUE,
    branch_name VARCHAR(100) NOT NULL,
    ifsc VARCHAR(11) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Seed Main Mumbai Branch
INSERT INTO branches (branch_code, branch_name, ifsc, address, city, state, pincode, status)
SELECT 'SKB001', 'SK Bank Main Branch Mumbai', 'SKBK0000001', 'Nariman Point Financial District', 'Mumbai', 'Maharashtra', '400021', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM branches WHERE branch_code = 'SKB001');

-- 2. Employees Table
CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(50) NOT NULL UNIQUE, -- e.g. SKB-EMP-1001
    admin_user_id BIGINT UNIQUE,
    branch_id BIGINT NOT NULL,
    department VARCHAR(50) NOT NULL DEFAULT 'OPERATIONS',
    designation VARCHAR(50) NOT NULL DEFAULT 'BRANCH_MANAGER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_user_id) REFERENCES admin_users(id),
    FOREIGN KEY (branch_id) REFERENCES branches(id)
);

-- 3. Recurring Deposits (RD) Table
CREATE TABLE IF NOT EXISTS recurring_deposits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    rd_number VARCHAR(50) NOT NULL UNIQUE,
    monthly_amount DECIMAL(15,2) NOT NULL,
    tenure_months INT NOT NULL DEFAULT 12,
    interest_rate DECIMAL(5,2) NOT NULL DEFAULT 7.25,
    maturity_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 4. Cheque Items Table
CREATE TABLE IF NOT EXISTS cheques (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    cheque_number VARCHAR(20) NOT NULL UNIQUE,
    amount DECIMAL(15,2) NOT NULL,
    payee_name VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED', -- ISSUED, CLEARED, STOPPED, BOUNCED
    cleared_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 5. Support Tickets & Disputes Table
CREATE TABLE IF NOT EXISTS support_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL, -- FAILED_PAYMENT, DEBIT_CARD, LOAN, ACCOUNT, DISPUTE
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, IN_PROGRESS, RESOLVED, CLOSED
    assigned_employee_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- 6. Fraud Alerts Table
CREATE TABLE IF NOT EXISTS fraud_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    transaction_ref VARCHAR(64),
    alert_type VARCHAR(50) NOT NULL, -- HIGH_VELOCITY, LOCATION_MISMATCH, LARGE_DEBIT, UNKNOWN_DEVICE
    risk_score INT NOT NULL DEFAULT 50,
    status VARCHAR(30) NOT NULL DEFAULT 'FLAGGED', -- FLAGGED, INVESTIGATING, CLEARED, BLOCKED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- 7. Standing Instructions & AutoPay Mandates
CREATE TABLE IF NOT EXISTS standing_instructions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    payee_vpa VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    frequency VARCHAR(30) NOT NULL DEFAULT 'MONTHLY', -- DAILY, WEEKLY, MONTHLY
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);
