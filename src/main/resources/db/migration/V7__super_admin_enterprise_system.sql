-- V7__super_admin_enterprise_system.sql: Super Admin Enterprise System & Separate Admin ID Schema

-- 1. Ensure admin_users contains admin_id column in SKB-ADMIN-000001 format
ALTER TABLE admin_users ADD COLUMN IF NOT EXISTS admin_id VARCHAR(50) UNIQUE;
ALTER TABLE admin_users ADD COLUMN IF NOT EXISTS mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE admin_users ADD COLUMN IF NOT EXISTS failed_login_count INT NOT NULL DEFAULT 0;
ALTER TABLE admin_users ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP NULL;
ALTER TABLE admin_users ADD COLUMN IF NOT EXISTS must_change_password BOOLEAN NOT NULL DEFAULT FALSE;

-- Update existing default admin with SKB-ADMIN-000001 format
UPDATE admin_users
SET admin_id = 'SKB-ADMIN-000001',
    password_hash = '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym502.o7gQvG9581O29Z2m',
    status = 'ACTIVE'
WHERE username = 'admin' OR admin_id IS NULL;

-- 2. Admin Login Logs Table
CREATE TABLE admin_login_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id VARCHAR(50) NOT NULL,
    admin_username VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    status VARCHAR(30) NOT NULL, -- SUCCESS, FAILED_PASSWORD, LOCKED, REVOKED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
