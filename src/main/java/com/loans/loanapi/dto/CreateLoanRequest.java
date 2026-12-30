package com.loans.loanapi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
public record CreateLoanRequest (
        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "KES")
        String currency,

        @NotNull
        @Min(1)
        @Max(360)
        Integer termMonths
){}
