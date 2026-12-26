package com.loans.loanapi.repositories;

import com.loans.loanapi.entities.Repayment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RepaymentRepository extends JpaRepository<Repayment, Long> {
    List<Repayment> findAllByLoanId(Long id);

    @Query("select r from Repayment  r join fetch r.loan")
    List<Repayment> findAllWithLoan();
}
