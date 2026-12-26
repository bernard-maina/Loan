package com.loans.loanapi.dto;

import com.loans.loanapi.entities.Repayment;
import java.math.BigDecimal;

public record LoanRepaymentResponse(Long id, Long loanId, BigDecimal amount, String currency) {
    public static LoanRepaymentResponse from (Repayment repayment){
        return new LoanRepaymentResponse(
                repayment.getId(),
                repayment.getLoan().getId(),
                repayment.getAmount(),
                repayment.getLoan().getCurrency()
        );
    }
}
