ALTER TABLE loans
    ADD COLUMN outstanding_balance NUMERIC(12, 2);

UPDATE loans l
SET outstanding_balance =
        l.amount - COALESCE(
                (
                    SELECT SUM(r.amount)
                    FROM repayments r
                    WHERE r.loan_id = l.id
                ),
                0
                   );

ALTER TABLE loans
    ALTER COLUMN outstanding_balance SET NOT NULL;

ALTER TABLE loans
    ADD CONSTRAINT outstanding_balance_valid
        CHECK (
            outstanding_balance >= 0
                AND outstanding_balance <= amount
            );


