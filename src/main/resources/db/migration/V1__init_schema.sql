-- V1__init_schema.sql: SK Bank of India & SK Payment Bank Core Schema

-- Roles and Users
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'ROLE_ADMIN',
    mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    mfa_secret VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Customers
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_number VARCHAR(30) NOT NULL UNIQUE,
    mobile VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    date_of_birth DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_KYC', -- PENDING_KYC, ACTIVE, FROZEN, CLOSED
    risk_category VARCHAR(20) NOT NULL DEFAULT 'LOW', -- LOW, MEDIUM, HIGH
    daily_transfer_limit DECIMAL(15,2) NOT NULL DEFAULT 100000.00,
    monthly_transfer_limit DECIMAL(15,2) NOT NULL DEFAULT 1000000.00,
    biometric_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE customer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL UNIQUE,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    country VARCHAR(50) DEFAULT 'India',
    pan_number VARCHAR(10) UNIQUE,
    aadhaar_masked VARCHAR(14),
    nominee_name VARCHAR(150),
    nominee_relation VARCHAR(50),
    nominee_dob DATE,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE kyc_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL, -- PAN, AADHAAR_OKYC, PASSPORT, VOTER_ID
    document_number VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
    verification_source VARCHAR(50) DEFAULT 'SANDBOX_ADAPTER',
    verified_at TIMESTAMP,
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Accounts & Ledger Architecture
CREATE TABLE account_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE, -- SAVINGS, CURRENT, INTERNAL_SUSPENSE, FEE_INCOME
    name VARCHAR(100) NOT NULL,
    min_balance DECIMAL(15,2) DEFAULT 0.00,
    annual_interest_rate DECIMAL(5,2) DEFAULT 0.00
);

CREATE TABLE bank_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    ifsc VARCHAR(11) NOT NULL DEFAULT 'SKBK0000001',
    account_type VARCHAR(30) NOT NULL, -- SAVINGS, CURRENT, INTERNAL_SUSPENSE
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, FROZEN, CLOSED
    available_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    ledger_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    opening_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Immutable Double-Entry Ledger Entries
CREATE TABLE ledger_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(64) NOT NULL,
    account_id BIGINT NOT NULL,
    entry_type VARCHAR(10) NOT NULL, -- DEBIT, CREDIT
    amount DECIMAL(15,2) NOT NULL,
    balance_after DECIMAL(15,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- Master Transactions Table
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
    idempotency_key VARCHAR(100) UNIQUE,
    from_account_id BIGINT,
    to_account_id BIGINT,
    external_account_number VARCHAR(50),
    external_ifsc VARCHAR(11),
    external_counterparty_name VARCHAR(150),
    transaction_type VARCHAR(30) NOT NULL, -- INTERNAL_TRANSFER, UPI, IMPS, NEFT, RTGS, BILL_PAY, REVERSAL, FEE
    amount DECIMAL(15,2) NOT NULL,
    charge DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL, -- PENDING, SUCCESS, FAILED, REVERSED, REFUNDED
    remarks VARCHAR(255),
    rrn VARCHAR(50) UNIQUE, -- Retrieval Reference Number
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account_id) REFERENCES bank_accounts(id),
    FOREIGN KEY (to_account_id) REFERENCES bank_accounts(id)
);

-- Bank Directory & Linked Banks
CREATE TABLE bank_directory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bank_name VARCHAR(150) NOT NULL,
    bank_code VARCHAR(30) NOT NULL UNIQUE,
    ifsc_prefix VARCHAR(4) NOT NULL,
    logo_url VARCHAR(255),
    supported_services VARCHAR(255) DEFAULT 'UPI,IMPS,NEFT,RTGS',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bank_branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bank_directory_id BIGINT NOT NULL,
    ifsc VARCHAR(11) NOT NULL UNIQUE,
    branch_name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    FOREIGN KEY (bank_directory_id) REFERENCES bank_directory(id)
);

CREATE TABLE linked_bank_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    bank_name VARCHAR(150) NOT NULL,
    account_number_masked VARCHAR(30) NOT NULL,
    ifsc VARCHAR(11) NOT NULL,
    account_holder_name VARCHAR(150) NOT NULL,
    vpa_linked VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- UPI Module
CREATE TABLE upi_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    vpa VARCHAR(100) NOT NULL UNIQUE, -- e.g. 9876543210@skbank
    qr_payload TEXT NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

CREATE TABLE payment_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_ref VARCHAR(64) NOT NULL UNIQUE,
    requester_vpa VARCHAR(100) NOT NULL,
    payer_vpa VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    remarks VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, EXPIRED
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Cards Module
CREATE TABLE cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    card_number_masked VARCHAR(19) NOT NULL,
    card_token VARCHAR(100) NOT NULL UNIQUE,
    expiry_month VARCHAR(2) NOT NULL,
    expiry_year VARCHAR(4) NOT NULL,
    card_type VARCHAR(20) NOT NULL DEFAULT 'VIRTUAL', -- VIRTUAL, PHYSICAL
    card_network VARCHAR(20) NOT NULL DEFAULT 'RUPAY', -- RUPAY, VISA, MASTERCARD
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, BLOCKED, LOCKED
    daily_atm_limit DECIMAL(12,2) DEFAULT 25000.00,
    daily_pos_limit DECIMAL(12,2) DEFAULT 100000.00,
    online_enabled BOOLEAN DEFAULT TRUE,
    international_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- Wallets Module
CREATE TABLE wallets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL UNIQUE,
    wallet_number VARCHAR(30) NOT NULL UNIQUE,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    kyc_status VARCHAR(30) NOT NULL DEFAULT 'MIN_KYC',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Bill Payments
CREATE TABLE bill_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    biller_category VARCHAR(50) NOT NULL, -- MOBILE_RECHARGE, DTH, ELECTRICITY, FASTAG, WATER, GAS
    biller_name VARCHAR(150) NOT NULL,
    consumer_number VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    bbps_reference_number VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Beneficiaries
CREATE TABLE beneficiaries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    beneficiary_name VARCHAR(150) NOT NULL,
    account_number VARCHAR(30) NOT NULL,
    ifsc VARCHAR(11) NOT NULL,
    bank_name VARCHAR(150) NOT NULL,
    nickname VARCHAR(50),
    cooling_period_end TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Notifications & Audit Logs & System Health
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL, -- TRANSACTION_SUCCESS, SECURITY_ALERT, SYSTEM_INFO
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_type VARCHAR(20) NOT NULL, -- CUSTOMER, ADMIN, SYSTEM
    actor_id VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50),
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE provider_integrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider_name VARCHAR(100) NOT NULL UNIQUE, -- BBPS_SANDBOX, PAN_VERIFY, AADHAAR_AUTH, UPI_PSP
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    mode VARCHAR(20) NOT NULL DEFAULT 'SANDBOX', -- SANDBOX, PRODUCTION
    api_key_masked VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'HEALTHY',
    last_health_check TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Pre-seed Initial Data (Roles, System Accounts, Bank Directory, Admin User)
INSERT INTO roles (name) VALUES ('ROLE_CUSTOMER'), ('ROLE_ADMIN');

-- Default Admin User (Password: Admin@12345, hashed with BCrypt)
INSERT INTO admin_users (username, email, password_hash, full_name, role, status)
VALUES ('admin', 'admin@skbank.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym502.o7gQvG9581O29Z2m', 'SK Bank System Administrator', 'ROLE_ADMIN', 'ACTIVE');

-- System Suspense & Fee Accounts for Double-Entry Ledger
INSERT INTO bank_accounts (account_number, ifsc, account_type, currency, status, available_balance, ledger_balance, opening_date)
VALUES ('SKBK_SUSPENSE_001', 'SKBK0000001', 'INTERNAL_SUSPENSE', 'INR', 'ACTIVE', 1000000000.00, 1000000000.00, CURRENT_DATE);

INSERT INTO bank_accounts (account_number, ifsc, account_type, currency, status, available_balance, ledger_balance, opening_date)
VALUES ('SKBK_FEE_INCOME_001', 'SKBK0000001', 'FEE_INCOME', 'INR', 'ACTIVE', 0.00, 0.00, CURRENT_DATE);

-- Bank Directory Pre-seed
INSERT INTO bank_directory (bank_name, bank_code, ifsc_prefix, logo_url, supported_services, is_active) VALUES
('SK Bank of India', 'SKBK', 'SKBK', '/assets/logos/skbank.png', 'UPI,IMPS,NEFT,RTGS,CARDS,BBPS', TRUE),
('State Bank of India', 'SBIN', 'SBIN', '/assets/logos/sbi.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('HDFC Bank', 'HDFC', 'HDFC', '/assets/logos/hdfc.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('ICICI Bank', 'ICIC', 'ICIC', '/assets/logos/icici.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('Axis Bank', 'UTIB', 'UTIB', '/assets/logos/axis.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('Punjab National Bank', 'PUNB', 'PUNB', '/assets/logos/pnb.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('Bank of Baroda', 'BARB', 'BARB', '/assets/logos/bob.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('Canara Bank', 'CNRB', 'CNRB', '/assets/logos/canara.png', 'UPI,IMPS,NEFT,RTGS', TRUE),
('Paytm Payments Bank', 'PYTM', 'PYTM', '/assets/logos/paytm.png', 'UPI,IMPS', TRUE),
('Airtel Payments Bank', 'AIRP', 'AIRP', '/assets/logos/airtel.png', 'UPI,IMPS', TRUE);
