package com.loans.loanapi.exceptions;

import java.util.Objects;

public class LoanNotPendingException extends RuntimeException{
    private final Long loanId;
    public LoanNotPendingException(Long loanId) {
        super("Loan " + loanId + " is not PENDING");
        this.loanId = loanId;
    }

    public Long getLoanId() {
        return loanId;
    }
}
