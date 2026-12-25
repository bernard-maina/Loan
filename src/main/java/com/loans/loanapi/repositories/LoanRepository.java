package com.loans.loanapi.repositories;

import com.loans.loanapi.entities.Loan;
import com.loans.loanapi.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByStatus(LoanStatus status);
}