-- V5__digital_documents_and_verifications.sql: Digital Banking Documents & Verification Schema

CREATE TABLE account_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(30) NOT NULL,
    ifsc VARCHAR(15) NOT NULL,
    bank_name VARCHAR(100) NOT NULL,
    holder_name VARCHAR(150),
    status VARCHAR(30) NOT NULL DEFAULT 'VERIFIED', -- VERIFIED, FAILED, UNAVAILABLE
    provider_ref VARCHAR(100),
    verified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE beneficiary_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    nickname VARCHAR(100),
    account_number_masked VARCHAR(30) NOT NULL,
    ifsc VARCHAR(15) NOT NULL,
    bank_name VARCHAR(100) NOT NULL,
    verified_name VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, PENDING_COOLING, REMOVED
    cooling_period_ends_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE generated_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id VARCHAR(64) NOT NULL UNIQUE,
    document_type VARCHAR(50) NOT NULL, -- PAYMENT_RECEIPT, PASSBOOK, BANK_STATEMENT, ACCOUNT_CONFIRMATION, WELCOME_LETTER
    customer_id BIGINT,
    account_id BIGINT,
    transaction_ref VARCHAR(64),
    file_path VARCHAR(255),
    verification_id VARCHAR(64) UNIQUE,
    qr_payload VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (account_id) REFERENCES bank_accounts(id)
);

CREATE TABLE receipt_verification_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    verification_id VARCHAR(64) NOT NULL,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    verified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
