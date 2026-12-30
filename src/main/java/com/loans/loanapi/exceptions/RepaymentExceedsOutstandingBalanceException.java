package com.loans.loanapi.exceptions;

import java.math.BigDecimal;

public class RepaymentExceedsOutstandingBalanceException extends RuntimeException {
    private final Long id;
    private final BigDecimal amount;
    private final BigDecimal balance;
    public RepaymentExceedsOutstandingBalanceException(Long id, BigDecimal amount, BigDecimal balance) {
        super("Repayment cannot exceed outstanding balance");
        this.id = id;
        this.amount = amount;
        this.balance = balance;
    }
    public long getId() {return id;}
    public BigDecimal getAmount() {return amount;}
    public BigDecimal getBalance() {return balance;}
}
