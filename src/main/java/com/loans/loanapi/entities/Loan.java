package com.loans.loanapi.entities;

import com.loans.loanapi.enums.LoanStatus;
import com.loans.loanapi.exceptions.LoanNotPendingException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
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
    protected Loan(){}
    public Loan(BigDecimal amount, String currency, Integer termMonths) {
        this.amount = amount;
        this.currency = currency;
        this.termMonths = termMonths;
        this.status = LoanStatus.PENDING;
    }
    public void cancel(){
        if (status != LoanStatus.PENDING){
            throw new LoanNotPendingException(id);
        }
        status = LoanStatus.CANCELLED;
    }
    public boolean activate() {
        if (this.status != LoanStatus.PENDING) {
            throw new LoanNotPendingException(id);
        }
        this.status = LoanStatus.ACTIVE;
        return true;
    }
    public Long getId() {return id;}
    public BigDecimal getAmount() {return amount;}
    public String getCurrency() {return currency;}
    public Integer getTermMonths() {return termMonths;}
    public LoanStatus getStatus() {return status;} 
    public OffsetDateTime getCreatedAt() {return createdAt;}
}