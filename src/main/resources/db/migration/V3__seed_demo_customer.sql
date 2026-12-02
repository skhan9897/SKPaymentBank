-- V3__seed_demo_customer.sql: Pre-seed Demo Customer and Account

INSERT INTO customers (customer_number, mobile, email, password_hash, full_name, date_of_birth, status, risk_category)
VALUES ('CUST10002001', '9876543210', 'demo@skbank.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym502.o7gQvG9581O29Z2m', 'Ramesh Kumar Sharma', '1995-05-15', 'ACTIVE', 'LOW');

SET @demo_cust_id = LAST_INSERT_ID();

INSERT INTO customer_profiles (customer_id, address_line1, city, state, pincode, pan_number, aadhaar_masked)
VALUES (@demo_cust_id, 'Flat 402, Green Enclave', 'Mumbai', 'Maharashtra', '400001', 'ABCDE1234F', '9876 5432 1098');

INSERT INTO bank_accounts (customer_id, account_number, ifsc, account_type, currency, status, available_balance, ledger_balance, opening_date)
VALUES (@demo_cust_id, '30987654321', 'SKBK0000001', 'SAVINGS', 'INR', 'ACTIVE', 5000.00, 5000.00, CURRENT_DATE);

INSERT INTO upi_profiles (customer_id, account_id, vpa, qr_payload, is_default)
VALUES (@demo_cust_id, LAST_INSERT_ID(), '9876543210@skbank', 'upi://pay?pa=9876543210@skbank&pn=Ramesh%20Kumar%20Sharma&mc=0000&mode=02', TRUE);
