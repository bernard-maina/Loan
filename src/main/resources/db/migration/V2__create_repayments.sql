CREATE TABLE repayments (
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                            loan_id BIGINT NOT NULL,

                            amount NUMERIC(12, 2) NOT NULL
                                CHECK (amount > 0),

                            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                            CONSTRAINT repayments_loan_id_fkey
                                FOREIGN KEY (loan_id)
                                    REFERENCES loans (id)
);

CREATE INDEX idx_repayments_loan_id
    ON repayments (loan_id);

