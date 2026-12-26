package com.loans.loanapi.controllers;

import com.loans.loanapi.dto.LoanRepaymentResponse;
import com.loans.loanapi.services.RepaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/repayments")
public class RepaymentController {
    private final RepaymentService repaymentService;

    public RepaymentController(RepaymentService repaymentService) {
        this.repaymentService = repaymentService;
    }

    @GetMapping
    public List<LoanRepaymentResponse> getAllRepayments(){
        return repaymentService.getAllRepayments();
    }

}
