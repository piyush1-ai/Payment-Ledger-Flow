CREATE TABLE transactions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    type        VARCHAR(20)    NOT NULL,
    amount      DECIMAL(19,4)  NOT NULL,
    created_at  DATETIME(6)    NOT NULL,
    CONSTRAINT chk_transactions_amount CHECK (amount > 0)
);

CREATE TABLE ledger_entries (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id  BIGINT         NOT NULL,
    wallet_id       BIGINT         NOT NULL,
    direction       VARCHAR(6)     NOT NULL,
    amount          DECIMAL(19,4)  NOT NULL,
    created_at      DATETIME(6)    NOT NULL,
    CONSTRAINT fk_ledger_transaction FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_ledger_wallet      FOREIGN KEY (wallet_id) REFERENCES wallets(id),
    CONSTRAINT chk_ledger_amount     CHECK (amount > 0),
    CONSTRAINT chk_ledger_direction  CHECK (direction IN ('DEBIT', 'CREDIT'))
);

INSERT INTO wallets (user_id, balance, type, status, created_at, updated_at)
VALUES (NULL, 0, 'SYSTEM', 'ACTIVE', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

--The pattern to remember is columns first, then constraints,
 --separated by commas, with no comma after the last one.