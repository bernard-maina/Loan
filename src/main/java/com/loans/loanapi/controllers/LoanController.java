package com.loans.loanapi.controllers;

import com.loans.loanapi.dto.CreateLoanRequest;
import com.loans.loanapi.dto.LoanRepaymentResponse;
import com.loans.loanapi.dto.LoanResponse;
import com.loans.loanapi.enums.LoanStatus;
import com.loans.loanapi.exceptions.LoanNotFoundException;
import com.loans.loanapi.exceptions.LoanNotPendingException;
import com.loans.loanapi.repositories.LoanRepository;
import com.loans.loanapi.services.LoanService;
import com.loans.loanapi.services.RepaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;
    private final RepaymentService repaymentService;

    public LoanController(LoanService loanService, RepaymentService repaymentService){
        this.loanService = loanService;
        this.repaymentService = repaymentService;
    }

    @GetMapping("/{id}")
    public LoanResponse getLoan(@PathVariable Long id){
        return loanService.getLoan(id);
    }

    @GetMapping("/{id}/repayments")
    public List<LoanRepaymentResponse> getLoanRepayments(@PathVariable Long id){
        return repaymentService.getLoanRepayments(id);
    }

    @PostMapping("/{id}/approval")
    public LoanResponse approveLoan(@PathVariable Long id){
        return loanService.getLoan(id);
    }

    @GetMapping
    public List<LoanResponse> listLoans(@RequestParam(required = false) LoanStatus status){
        return loanService.listLoans(status);
    }

    @PostMapping
    public ResponseEntity<LoanResponse> createLoan(@RequestBody CreateLoanRequest request){
        var newLoan = loanService.createLoan(request);
        return ResponseEntity
                .created(URI.create("/loans/" + newLoan.id()))
                .body(newLoan);
    }

    @PostMapping("/{id}/cancellation")
    public ResponseEntity<LoanResponse> cancelLoan(@PathVariable long id) {
        try {
            return ResponseEntity.ok(loanService.cancelLoan(id));

        } catch (LoanNotFoundException e) {
            return ResponseEntity.notFound().build();

        } catch (LoanNotPendingException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}