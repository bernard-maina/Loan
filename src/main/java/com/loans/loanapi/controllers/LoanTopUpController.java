package com.loans.loanapi.controllers;

import com.loans.loanapi.entities.Loan;
import com.loans.loanapi.repositories.LoanRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

//@RestController
//@RequestMapping("/loans")
public class LoanTopUpController {
    private final LoanRepository loanRepository;
    private BigDecimal topUpAmount;

    public LoanTopUpController(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

//    @GetMapping("/{id}/topUpLoan")
//    public Loan topUp(@PathVariable Long id, @RequestParam double amount) {
//        Loan loan = loanRepository.findById(id).get();
//        topUpAmount = new BigDecimal(amount);
//        loan.setAmount(loan.getAmount().add(topUpAmount));
//        return loan;
//    }
}
