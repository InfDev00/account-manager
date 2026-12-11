DROP DATABASE IF EXISTS account_db;
CREATE DATABASE account_db;

USE account_db;

CREATE TABLE account (
    id      BIGINT       PRIMARY KEY AUTO_INCREMENT,
    name    VARCHAR(100) NOT NULL,
    balance BIGINT       NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

CREATE TABLE history (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    account_id BIGINT       NOT NULL,
    amount     BIGINT       NOT NULL,
    memo       VARCHAR(255),
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES account (id)
);

CREATE INDEX idx_history_account_id ON history (account_id);
