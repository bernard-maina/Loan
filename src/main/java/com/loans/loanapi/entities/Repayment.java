package com.loans.loanapi.entities;

import com.loans.loanapi.enums.LoanStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "repayments")
public class Repayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(
            name = "created_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private OffsetDateTime createdAt;

    protected Repayment(){}

    public Repayment(Loan loan, BigDecimal amount){
        this.loan = loan;
        this.amount = amount;
    }

    public Long getId() {return id;}
    public Loan getLoan() {return loan;}
    public BigDecimal getAmount() {return amount;}
    public OffsetDateTime getCreatedAt() {return createdAt;}
}
