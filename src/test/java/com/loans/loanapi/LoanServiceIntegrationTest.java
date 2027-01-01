package com.loans.loanapi;

import com.loans.loanapi.dto.CreateLoanRequest;
import com.loans.loanapi.entities.Loan;
import com.loans.loanapi.services.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class LoanServiceIntegrationTest {
    @Autowired
    LoanService loanService;

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void repaying_5000_of_20000_saves_the_amount_paid(){
        var loan = new CreateLoanRequest(
            new BigDecimal("20000"),
            "KES",
            12
        );
        var createdLoan = loanService.createLoan(loan);
        var id = createdLoan.id();
        loanService.approveLoan(id);


    }
}
