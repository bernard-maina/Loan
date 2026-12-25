package com.loans.loanapi.dto;

import com.loans.loanapi.entities.Loan;
import com.loans.loanapi.enums.LoanStatus;

import java.math.BigDecimal;

public record LoanResponse(Long id, BigDecimal amount, String currency, int termMonths, LoanStatus status) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getAmount(),
                loan.getCurrency(),
                loan.getTermMonths(),
                loan.getStatus()
        );
    }
}
