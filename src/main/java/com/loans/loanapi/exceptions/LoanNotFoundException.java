package com.loans.loanapi.exceptions;

import java.util.Objects;

public class LoanNotFoundException extends RuntimeException {
    private final Long loanId;
    public LoanNotFoundException(Long loanId){
        super("Loan " + Objects.requireNonNull(loanId)+ " not found");
        this.loanId = loanId;
    }

    public Long getLoanId() {
        return loanId;
    }
}