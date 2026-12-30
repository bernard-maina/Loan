package com.loans.loanapi.exceptions;

import java.util.Objects;

public class LoanNotActiveException extends RuntimeException {
    private final Long loanId;

    public LoanNotActiveException(Long loanId) {
        super("Loan " + Objects.requireNonNull(loanId) + " is not ACTIVE");
        this.loanId = loanId;
    }

    public Long getLoanId() {
        return loanId;
    }
}
