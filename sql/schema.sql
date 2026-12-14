CREATE DATABASE IF NOT EXISTS ledger_core;
USE ledger_core;

CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    CHECK (balance >= 0.00)
);

CREATE TABLE transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_account_id BIGINT NULL,
    to_account_id BIGINT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    tx_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (to_account_id) REFERENCES accounts(account_id)
);

-- Insert 2 test users and 2 test accounts so we have data right away
INSERT INTO users (full_name, email) VALUES ('Arun Kumar', 'arun@example.com'),
                                            ('Priya Sharma', 'priya@example.com');
INSERT INTO accounts (user_id, account_number, balance) VALUES (1, 'ACC1001', 5000.00),
                                                                (2, 'ACC1002', 2000.00);



CREATE DATABASE IF NOT EXISTS ledger_core_test;
USE ledger_core_test;

CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    CHECK (balance >= 0.00)
);

CREATE TABLE transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_account_id BIGINT NULL,
    to_account_id BIGINT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    tx_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (to_account_id) REFERENCES accounts(account_id)
);