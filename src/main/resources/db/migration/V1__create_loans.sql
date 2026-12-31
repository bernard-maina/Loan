CREATE TABLE loans (
                       id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                       amount NUMERIC(12, 2) NOT NULL
                           CHECK (amount > 0),

                       currency VARCHAR(3) NOT NULL
                           CHECK (currency = 'KES'),

                       term_months INTEGER NOT NULL
                           CHECK (term_months BETWEEN 1 AND 360),

                       status VARCHAR(20) NOT NULL
                           CHECK (status IN (
                                             'PENDING',
                                             'ACTIVE',
                                             'CLOSED',
                                             'CANCELLED',
                                             'WRITTEN_OFF'
                               )),

                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
