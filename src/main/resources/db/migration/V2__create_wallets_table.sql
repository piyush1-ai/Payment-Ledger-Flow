CREATE TABLE wallets (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT         NULL,
    balance     DECIMAL(19,4)  NOT NULL DEFAULT 0,
    type        VARCHAR(20)    NOT NULL,
    status      VARCHAR(20)    NOT NULL,
    created_at  DATETIME(6)    NOT NULL,
    updated_at  DATETIME(6)    NOT NULL,
    CONSTRAINT uk_wallets_user    UNIQUE (user_id),
    CONSTRAINT fk_wallets_user    FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_wallets_balance CHECK (type = 'SYSTEM' OR balance >= 0)
);