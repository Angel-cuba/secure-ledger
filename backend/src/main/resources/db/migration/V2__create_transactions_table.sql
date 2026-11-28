CREATE TABLE transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY,

    user_id BIGINT NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    description VARCHAR(500) NOT NULL,
    counterparty_iban VARCHAR(34) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_transactions
        PRIMARY KEY (id),

    CONSTRAINT fk_transactions_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_transactions_amount
        CHECK (amount > 0 AND amount <> 'NaN'::NUMERIC),

    CONSTRAINT chk_transactions_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_transactions_description
        CHECK (BTRIM(description) <> ''),

    CONSTRAINT chk_transactions_iban
        CHECK (counterparty_iban ~ '^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$')
);