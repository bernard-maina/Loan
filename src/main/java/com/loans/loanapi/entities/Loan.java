package com.loans.loanapi.entities;

import com.loans.loanapi.enums.LoanStatus;
import com.loans.loanapi.exceptions.LoanNotActiveException;
import com.loans.loanapi.exceptions.LoanNotPendingException;
import com.loans.loanapi.exceptions.RepaymentExceedsOutstandingBalanceException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(
            name = "outstanding_balance",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal outstandingBalance;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(name = "term_months", nullable = false)
    private Integer termMonths;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status = LoanStatus.PENDING;
    @Column(
            name = "created_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private OffsetDateTime createdAt;
    @Column(name = "approved_at", nullable = true)
    private OffsetDateTime approvedAt;
    protected Loan(){}
    public Loan(BigDecimal amount, String currency, Integer termMonths) {
        this.amount = Objects.requireNonNull(amount, "Loan amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Loan amount must be positive");
        }
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");

        if (currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be blank");
        }
        this.termMonths = Objects.requireNonNull(termMonths, "Term cannot be null");

        if (termMonths <= 0) {
            throw new IllegalArgumentException("Term must be positive");
        }
        this.outstandingBalance = this.amount;
        this.status = LoanStatus.PENDING;
    }
    public void cancel(){
        if (status != LoanStatus.PENDING){
            throw new LoanNotPendingException(id);
        }
        status = LoanStatus.CANCELLED;
    }
    public void activate() {
        if (this.status != LoanStatus.PENDING) {
            throw new LoanNotPendingException(id);
        }
        this.status = LoanStatus.ACTIVE;
        this.approvedAt = OffsetDateTime.now();
    }

    public void repay(BigDecimal repaymentAmount){
        if(status != LoanStatus.ACTIVE){
            throw new LoanNotActiveException(id);
        }
        if (repaymentAmount == null ||
                repaymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Repayment must be greater than zero"
            );
        }
        if (repaymentAmount.compareTo(this.outstandingBalance) > 0) {
            throw new RepaymentExceedsOutstandingBalanceException(id, repaymentAmount, outstandingBalance);
        }
        this.outstandingBalance =
                this.outstandingBalance.subtract(repaymentAmount);
        if (this.outstandingBalance.compareTo(BigDecimal.ZERO) == 0) {
            this.status = LoanStatus.CLOSED;
        }
    }
    public Long getId() {return id;}
    public BigDecimal getAmount() {return amount;}
    public BigDecimal getOutstandingBalance() {return outstandingBalance;}
    public String getCurrency() {return currency;}
    public Integer getTermMonths() {return termMonths;}
    public LoanStatus getStatus() {return status;} 
    public OffsetDateTime getCreatedAt() {return createdAt;}
    public OffsetDateTime getApprovedAt() {return approvedAt;}
}