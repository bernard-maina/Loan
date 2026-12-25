package com.loans.loanapi.dto;

import java.math.BigDecimal;
public record CreateLoanRequest (
        BigDecimal amount,
        String currency,
        int termMonths
){}
