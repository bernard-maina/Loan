package com.loans.loanapi.services;

import com.loans.loanapi.dto.CreateLoanRequest;
import com.loans.loanapi.dto.LoanRepaymentResponse;
import com.loans.loanapi.dto.LoanResponse;
import com.loans.loanapi.entities.Loan;
import com.loans.loanapi.entities.Repayment;
import com.loans.loanapi.enums.LoanStatus;
import com.loans.loanapi.exceptions.LoanNotFoundException;
import com.loans.loanapi.exceptions.LoanNotPendingException;
import com.loans.loanapi.repositories.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanService {
    private final LoanRepository loanRepository;
    public LoanService(LoanRepository loanRepository){
        this.loanRepository = loanRepository;
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoan(Long id){
        var loan = loanRepository.findById(id).orElseThrow(
                () -> new LoanNotFoundException(id)
        );
        return LoanResponse.from(loan);
    }

    @Transactional
    public LoanResponse createLoan(CreateLoanRequest req){
        var loan = new Loan(req.amount(), req.currency(), req.termMonths());
        var savedLoan = loanRepository.save(loan);
        return LoanResponse.from(savedLoan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> listLoans(LoanStatus status){
        var loans = status == null ? loanRepository.findAll() : loanRepository.findByStatus(status);
        return loans.stream()
                .map(LoanResponse::from)
                .toList();
    }

    @Transactional
    public LoanResponse approveLoan(Long id) {
        var loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        loan.activate();
        return LoanResponse.from(loan);
    }

    @Transactional
    public LoanResponse cancelLoan(Long id){
        var loan = loanRepository.findById(id).orElseThrow(() -> new LoanNotFoundException(id));
        loan.cancel();
        return LoanResponse.from(loan);
    }

}