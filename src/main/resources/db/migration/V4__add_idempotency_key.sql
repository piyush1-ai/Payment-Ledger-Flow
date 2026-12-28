
ALTER TABLE transactions
    ADD COLUMN idempotency_key VARCHAR(64),
    ADD COLUMN initiator_wallet_id BIGINT,
    ADD CONSTRAINT fk_transactions_initiator
        FOREIGN KEY (initiator_wallet_id) REFERENCES wallets(id),
    ADD CONSTRAINT uk_transactions_initiator_key
        UNIQUE (initiator_wallet_id, idempotency_key);

