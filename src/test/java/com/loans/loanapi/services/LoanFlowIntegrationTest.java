package com.loans.loanapi.services;

import com.loans.loanapi.TestContainersConfiguration;
import com.loans.loanapi.dto.CreateLoanRequest;
import com.loans.loanapi.dto.CreateRepaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestContainersConfiguration.class)
public class LoanFlowIntegrationTest{
    @Autowired LoanService loanService;
    @Autowired RepaymentService repaymentService;
    @Autowired JdbcTemplate jdbc;

    @Test
    void create_new_loan_approve_and_repay(){
        var loan = new CreateLoanRequest(
                new BigDecimal("20000.00"),
                "KES",
                12
        );
        var loanId = loanService.createLoan(loan).id();
        loanService.approveLoan(loanId);
        repaymentService.repay(loanId, new CreateRepaymentRequest(new BigDecimal("5000.00")));
        BigDecimal repaymentRow = jdbc.queryForObject("select amount from repayments where loan_id = ?", BigDecimal.class, loanId);
        BigDecimal loanOutstandingBalance = jdbc.queryForObject("select outstanding_balance from loans where id = ?", BigDecimal.class, loanId);

        assertThat(repaymentRow).isEqualByComparingTo("5000.00");
        assertThat(loanOutstandingBalance).isEqualByComparingTo("15000.00");
    }

    @Test
    void cancelling_a_new_loan_persists_cancelled_status() {
        var loan  = new CreateLoanRequest(
                new BigDecimal("10000.00"),
                "KES",
                12
        );

        var loanId = loanService.createLoan(loan).id();
        loanService.cancelLoan(loanId);

        String cancelledLoan = jdbc.queryForObject("select status from loans where id = ?", String.class, loanId);

        assertThat(cancelledLoan).isEqualTo("CANCELLED");
    }
}