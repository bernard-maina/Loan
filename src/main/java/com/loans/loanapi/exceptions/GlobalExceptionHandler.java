package com.loans.loanapi.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final String BASE = "https://loans.example/problems/";

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "The request body is missing, malformed, or contains invalid JSON.",
                "malformed-request",
                "Malformed request"
        );
        return handleExceptionInternal(
                ex, problem, headers, status, request
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "One or more request fields failed validation.",
                "validation-failed",
                "Validation failed"
        );
        List<Map<String, String>> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> Map.of(
                        "field", err.getField(),
                        "message", err.getDefaultMessage()
                ))
                .toList();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(
                ex, problem, headers, status, request
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "A request parameter has an invalid value.",
                "invalid-parameter",
                "Invalid parameter"
        );
        problem.setProperty("parameter", ex.getName());
        return problem;
    }

    @ExceptionHandler(LoanNotFoundException.class)
    public ProblemDetail handleLoanNotFoundException(LoanNotFoundException ex) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.NOT_FOUND,
                "Loan " + ex.getLoanId() + " does not exist",
                "loan-not-found",
                "Loan not found"
        );
        problem.setProperty("loanId", ex.getLoanId());
        return problem;
    }

    @ExceptionHandler(LoanNotPendingException.class)
    public ProblemDetail handleLoanNotPendingException(LoanNotPendingException ex) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.CONFLICT,
                "Loan " + ex.getLoanId() + " is not PENDING",
                "loan-not-pending",
                "Loan not pending"
        );
        problem.setProperty("loanId", ex.getLoanId());
        return problem;
    }

    @ExceptionHandler(LoanNotActiveException.class)
    public  ProblemDetail handleLoanNotActiveException(LoanNotActiveException ex){
        ProblemDetail problem = createProblemDetail(
                HttpStatus.CONFLICT,
                "loan " + ex.getLoanId() + " is not ACTIVE",
                "loan-not-active",
                "Loan not active"
        );
        problem.setProperty("loanId", ex.getLoanId());
        return problem;
    }

    @ExceptionHandler(RepaymentExceedsOutstandingBalanceException.class)
    public  ProblemDetail handleRepaymentExceedsOutstandingBalanceException(RepaymentExceedsOutstandingBalanceException ex){
        ProblemDetail problem = createProblemDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Repayment cannot exceed outstanding balance",
                "repayment-exceeds-balance",
                "Repayment exceeds outstanding balance"
        );
        problem.setProperty("loanId", ex.getId());
        problem.setProperty("amount", ex.getAmount());
        problem.setProperty("outstandingBalance", ex.getBalance());
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        var errorId = UUID.randomUUID();
        log.error("Unexpected application error {}", errorId, ex);
        ProblemDetail problem = createProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                "internal-error",
                "Internal server error"
        );
        problem.setInstance(URI.create("urn:uuid:" + errorId));
        return problem;
    }

    private ProblemDetail createProblemDetail(HttpStatus status, String detail, String type, String title){
        ProblemDetail prb = ProblemDetail.forStatusAndDetail(status, detail);
        prb.setType(URI.create(BASE + type));
        prb.setTitle(title);
        prb.setProperty("timestamp", Instant.now());
        return prb;
    }
}
