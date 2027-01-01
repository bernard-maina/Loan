package com.loans.loanapi.entities;

import com.loans.loanapi.enums.LoanStatus;
import com.loans.loanapi.exceptions.LoanNotActiveException;
import com.loans.loanapi.exceptions.LoanNotPendingException;
import com.loans.loanapi.exceptions.RepaymentExceedsOutstandingBalanceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

class LoanTest {
    private void activeLoanHelper(Loan loan){
        loan.activate();
    }

    @Test
    void a_new_loan_keeps_the_currency_it_was_given(){
        Loan loan = new Loan(
                new BigDecimal("19600.00"),
                "USD",
                12
        );
        assertThat(loan.getCurrency()).isEqualTo("USD");
    }

    @Test
    void activating_a_loan_makes_it_active_and_sets_approvedAt(){
        Loan loan = new Loan(
                new BigDecimal("19600.00"),
                "KES",
                12
        );
        activeLoanHelper(loan);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.getApprovedAt()).isNotNull();
    }

    @Test
    void repaying_5000_0f_20000_leaves_15000(){
        Loan loan = new Loan(
                new BigDecimal("20000.00"),
                "KES",
                12
        );
        activeLoanHelper(loan);
        loan.repay(new BigDecimal("5000.00"));
        assertThat(loan.getOutstandingBalance()).isEqualByComparingTo("15000");
    }

    @Test
    void repaying_exact_balance_closes_the_loan(){
        Loan loan = new Loan(
                new BigDecimal("20000.00"),
                "KES",
                12
        );

        activeLoanHelper(loan);
        loan.repay(new BigDecimal("20000"));
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.CLOSED);
        assertThat(loan.getOutstandingBalance()).isEqualByComparingTo("0");
    }

    @Test
    void overpayment_throws_an_exception(){
        Loan loan = new Loan(
                new BigDecimal("20000.00"),
                "KES",
                12
        );
        activeLoanHelper(loan);
        var ex = catchThrowableOfType(
                RepaymentExceedsOutstandingBalanceException.class,
                () -> loan.repay(new BigDecimal("25000.00")));
        assertThat(ex).isNotNull();
        assertThat(ex.getAmount()).isEqualByComparingTo("25000");
        assertThat(ex.getBalance()).isEqualByComparingTo("20000");
        assertThat(loan.getOutstandingBalance()).isEqualByComparingTo("20000");
    }

    @Test
    void repaying_a_pending_loan_is_refused(){
        Loan loan = new Loan(
                new BigDecimal("20000.00"),
                "KES",
                12
        );

        assertThatThrownBy(() -> loan.repay(new BigDecimal("10000.00"))).isInstanceOf(LoanNotActiveException.class);
    }
}