-- V4__enterprise_admin_control_center.sql: Enterprise Admin Control Center Schema

-- 1. Fine-Grained RBAC Tables
CREATE TABLE admin_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE, -- SUPER_ADMIN, BANK_ADMIN, OPERATIONS_ADMIN, ACCOUNT_ADMIN, PAYMENT_ADMIN, KYC_ADMIN, RISK_ADMIN, SUPPORT_ADMIN, SETTLEMENT_ADMIN, SECURITY_ADMIN, AUDITOR, READ_ONLY_ADMIN
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE admin_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    module VARCHAR(50) NOT NULL, -- CUSTOMER, ACCOUNT, TRANSACTION, PAYMENT, BANK_DIRECTORY, KYC, RISK, REFUND, DISPUTE, SETTLEMENT, CONFIGURATION, NOTIFICATION, APP_CONTROL, AUDIT
    action VARCHAR(50) NOT NULL, -- READ, CREATE, UPDATE, APPROVE, REJECT, FREEZE, REVERSE, DELETE
    description VARCHAR(255),
    CONSTRAINT uk_permission UNIQUE (module, action)
);

CREATE TABLE admin_role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES admin_roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES admin_permissions(id) ON DELETE CASCADE
);

CREATE TABLE admin_user_roles (
    admin_user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (admin_user_id, role_id),
    FOREIGN KEY (admin_user_id) REFERENCES admin_users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES admin_roles(id) ON DELETE CASCADE
);

-- 2. Sessions, Audit Logging & Maker-Checker Requests
CREATE TABLE admin_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    ip_address VARCHAR(50),
    device_info VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, REVOKED, EXPIRED
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_user_id) REFERENCES admin_users(id)
);

CREATE TABLE admin_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT,
    admin_username VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(50) NOT NULL,
    target_record VARCHAR(100),
    ip_address VARCHAR(50),
    details TEXT,
    correlation_id VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE admin_approval_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requester_id BIGINT NOT NULL,
    checker_id BIGINT,
    action_type VARCHAR(100) NOT NULL, -- FINANCIAL_REVERSAL, ACCOUNT_CLOSURE, LIMIT_INCREASE, RISK_RULE_CHANGE
    payload TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (requester_id) REFERENCES admin_users(id)
);

-- 3. Configuration, Risk & Governance
CREATE TABLE system_configurations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    category VARCHAR(50) NOT NULL, -- LIMITS, FEES, TIMEOUTS, SYSTEM
    description VARCHAR(255),
    updated_by VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE risk_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_code VARCHAR(50) NOT NULL UNIQUE,
    rule_name VARCHAR(150) NOT NULL,
    threshold_amount DECIMAL(15,2),
    action_type VARCHAR(50) NOT NULL, -- FLAG, FREEZE, BLOCK, REVIEW
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE risk_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    transaction_ref VARCHAR(64),
    alert_type VARCHAR(50) NOT NULL, -- HIGH_VOLUME, VELOCITY_SPIKE, DEVICE_CHANGE, UNUSUAL_AMOUNT
    risk_score INT NOT NULL DEFAULT 50,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, UNDER_INVESTIGATION, CLOSED, RESOLVED
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE fraud_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    case_number VARCHAR(50) NOT NULL UNIQUE,
    assigned_admin_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, IN_REVIEW, CONFIRMED_FRAUD, DISMISSED
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- 4. Operations, Disputes, Refunds & Settlements
CREATE TABLE disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    transaction_ref VARCHAR(64) NOT NULL,
    category VARCHAR(50) NOT NULL, -- UNAUTHORIZED, DOUBLE_DEBIT, NON_RECEIPT, WRONG_AMOUNT
    claim_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, UNDER_REVIEW, RESOLVED_CUSTOMER, RESOLVED_MERCHANT, ESCALATED
    resolution_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    transaction_ref VARCHAR(64) NOT NULL,
    refund_ref VARCHAR(64) NOT NULL UNIQUE,
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, PROCESSED
    reason VARCHAR(255),
    approved_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE settlements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_reference VARCHAR(64) NOT NULL UNIQUE,
    provider_name VARCHAR(100) NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    transaction_count INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SETTLED', -- SETTLED, MISMATCH, PENDING
    reconciled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE support_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL, -- PAYMENT, ACCOUNT, KYC, SECURITY
    subject VARCHAR(255) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, URGENT
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, IN_PROGRESS, RESOLVED, CLOSED
    assigned_admin_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE notification_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_code VARCHAR(50) NOT NULL UNIQUE,
    type VARCHAR(30) NOT NULL, -- EMAIL, SMS, PUSH, IN_APP
    subject VARCHAR(255),
    body_content TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE application_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    platform VARCHAR(20) NOT NULL DEFAULT 'ANDROID',
    version_code INT NOT NULL,
    version_name VARCHAR(20) NOT NULL,
    min_supported_version INT NOT NULL,
    force_update BOOLEAN NOT NULL DEFAULT FALSE,
    update_url VARCHAR(255) NOT NULL,
    release_notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Pre-seed Enterprise Admin Roles
INSERT INTO admin_roles (code, name, description) VALUES
('SUPER_ADMIN', 'Super Administrator', 'Full unrestricted control across all banking and system modules'),
('BANK_ADMIN', 'Bank Administrator', 'Overall bank management, product rules, and configuration'),
('OPERATIONS_ADMIN', 'Operations Administrator', 'Customer support, account controls, and general operations'),
('ACCOUNT_ADMIN', 'Account Administrator', 'Customer account lifecycle, limits, and restrictions'),
('PAYMENT_ADMIN', 'Payment Administrator', 'Payment provider configurations, UPI/IMPS/NEFT/RTGS gateways'),
('KYC_ADMIN', 'KYC & Compliance Officer', 'KYC verification, document reviews, and AML checks'),
('RISK_ADMIN', 'Risk & Fraud Analyst', 'Fraud alerts, velocity rules, and account takeover investigation'),
('SUPPORT_ADMIN', 'Customer Support Specialist', 'Customer ticket handling and service communications'),
('SETTLEMENT_ADMIN', 'Settlement & Reconciliation Officer', 'Interbank settlements, batch clearing, and reconciliation'),
('SECURITY_ADMIN', 'Security Administrator', 'Admin user management, MFA enforcement, and active session control'),
('AUDITOR', 'Compliance Auditor', 'Read-only audit logging and regulatory reporting access'),
('READ_ONLY_ADMIN', 'Read Only Admin', 'Read-only inspection access across general dashboard screens');

-- Assign SUPER_ADMIN role to default admin user
INSERT INTO admin_user_roles (admin_user_id, role_id)
SELECT u.id, r.id FROM admin_users u, admin_roles r WHERE u.username = 'admin' AND r.code = 'SUPER_ADMIN';

-- Seed Application Version Entry
INSERT INTO application_versions (platform, version_code, version_name, min_supported_version, force_update, update_url, release_notes, is_active)
VALUES ('ANDROID', 100, '1.0.0', 100, FALSE, 'https://play.google.com/store/apps/details?id=com.bank.skpaymentbank', 'Initial Release of SK Payment Bank Mobile App', TRUE);
