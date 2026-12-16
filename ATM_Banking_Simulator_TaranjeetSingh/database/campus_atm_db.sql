CREATE DATABASE IF NOT EXISTS campus_atm_db;
USE campus_atm_db;

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- Test pins
-- Account 10010001, PIN: 1234
-- Account 10010002, PIN: 5678
INSERT INTO accounts (account_number, customer_name, pin_hash, balance)
VALUES
    ('10010001', 'Taranjeet Singh', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 500.00),
    ('10010002', 'Prabhjit Singh', 'f6e0a1e2ac41945a9aa7ff8a8aaa0cebc12a3bcc981a929ad5fe810a0b76226', 1200.00);