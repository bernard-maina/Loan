package com.loans.loanapi.services;

import com.loans.loanapi.dto.CreateRepaymentRequest;
import com.loans.loanapi.dto.LoanRepaymentResponse;
import com.loans.loanapi.entities.Repayment;
import com.loans.loanapi.exceptions.LoanNotFoundException;
import com.loans.loanapi.repositories.LoanRepository;
import com.loans.loanapi.repositories.RepaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepaymentService {
    private final RepaymentRepository repaymentRepository;
    private final LoanRepository loanRepository;

    public RepaymentService(RepaymentRepository repaymentRepository, LoanRepository loanRepository) {
        this.repaymentRepository = repaymentRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional(readOnly = true)
    public List<LoanRepaymentResponse> getAllRepayments(){
        var repayments = repaymentRepository.findAllWithLoan();
        return repayments.stream()
                .map(LoanRepaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanRepaymentResponse> getLoanRepayments(Long id){
        var loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        var repayments = repaymentRepository.findAllByLoanId(id);
        return repayments.stream()
                .map(LoanRepaymentResponse::from)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public LoanRepaymentResponse repay(Long id, CreateRepaymentRequest repaymentRequest){
            var loan = loanRepository.findById(id)
                    .orElseThrow(() -> new LoanNotFoundException(id));
            loan.repay(repaymentRequest.amount());
            var repayment = repaymentRepository.save(new Repayment(loan, repaymentRequest.amount()));
            return LoanRepaymentResponse.from(repayment);
    }

}
