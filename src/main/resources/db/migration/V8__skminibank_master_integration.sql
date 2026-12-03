-- V8__skminibank_master_integration.sql: Master Integration of SKMiniBank Modules

-- 1. ATM Card Requests Table
CREATE TABLE atm_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    card_type VARCHAR(50) NOT NULL DEFAULT 'DEBIT_CLASSIC', -- DEBIT_CLASSIC, DEBIT_PLATINUM, DEBIT_RUPAY
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, DISPATCHED, DELIVERED, REJECTED
    dispatched_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 2. Cheque Book Requests Table
CREATE TABLE cheque_book_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    leaves_count INT NOT NULL DEFAULT 25, -- 25, 50, 100
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, DISPATCHED, DELIVERED, REJECTED
    dispatched_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 3. Fixed Deposits Table
CREATE TABLE fixed_deposits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    fd_number VARCHAR(50) NOT NULL UNIQUE,
    principal_amount DECIMAL(15,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL DEFAULT 7.50,
    tenure_months INT NOT NULL DEFAULT 12,
    maturity_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, CLOSED, PREMATURE_CLOSED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 4. Loans Table
CREATE TABLE loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    loan_number VARCHAR(50) NOT NULL UNIQUE,
    loan_type VARCHAR(50) NOT NULL, -- PERSONAL, HOME, EDUCATION, BUSINESS
    amount DECIMAL(15,2) NOT NULL,
    emi_amount DECIMAL(15,2) NOT NULL,
    tenure_months INT NOT NULL DEFAULT 24,
    interest_rate DECIMAL(5,2) NOT NULL DEFAULT 10.50,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, DISBURSED, REJECTED, CLOSED
    disbursed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

-- 5. Bill Payments Table
CREATE TABLE bill_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    biller_type VARCHAR(50) NOT NULL, -- ELECTRICITY, GAS, CREDIT_CARD, RECHARGE
    consumer_number VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS', -- SUCCESS, FAILED, PENDING
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);
