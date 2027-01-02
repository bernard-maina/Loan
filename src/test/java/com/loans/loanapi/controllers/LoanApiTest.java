package com.loans.loanapi.controllers;

import com.loans.loanapi.TestContainersConfiguration;
import com.loans.loanapi.dto.CreateLoanRequest;
import com.loans.loanapi.dto.LoanRepaymentResponse;
import com.loans.loanapi.dto.LoanResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestContainersConfiguration.class)
public class LoanApiTest{
    @Autowired RestTestClient client;
    private Long loanCreatorHelper(CreateLoanRequest req){
        var res = client.post()
                .uri("/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(LoanResponse.class)
                .returnResult();
        return res.getResponseBody().id();
    }

    @Test
    void creating_a_loan_returns_pending_loan_when_retrieved() {
        var result = client.post()
                .uri("/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                    {
                        "amount": 20000,
                        "currency": "KES",
                        "termMonths": 6
                    }
                    """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody(LoanResponse.class)
                .returnResult();
        var location = result.getResponseHeaders().getLocation();
        client.get()
                .uri(location)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("PENDING");
    }

    @Test
    void approving_a_loan_returns_active_and_get_confirms_it() {

        Long loanId = loanCreatorHelper(new CreateLoanRequest(
                new BigDecimal("20000.00"), "KES", 6
        ));

        client.post()
                .uri("/loans/{id}/approval", loanId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("ACTIVE");

        client.get()
                .uri("/loans/{id}", loanId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }


    @Test
    void repaying_a_loan_returns_created_and_location() {

        Long loanId = loanCreatorHelper(new CreateLoanRequest(
                new BigDecimal("20000.00"), "KES", 6
        ));

        client.post()
                .uri("/loans/{id}/approval", loanId)
                .exchange()
                .expectStatus().isOk();

        var result = client.post()
                .uri("/loans/{id}/repayments", loanId)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                {"amount": 5000}
                """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(LoanRepaymentResponse.class)
                .returnResult();

        var repayment = result.getResponseBody();
        var location = result.getResponseHeaders().getLocation();

        assertThat(location.toString())
                .endsWith("/" + repayment.id());
    }


    @Test
    void overpaying_a_loan_returns_unprocessable_entity_problem() {

        Long loanId = loanCreatorHelper(new CreateLoanRequest(
                new BigDecimal("20000.00"), "KES", 6
        ));

        client.post()
                .uri("/loans/{id}/approval", loanId)
                .exchange()
                .expectStatus().isOk();

        client.post()
                .uri("/loans/{id}/repayments", loanId)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                    {"amount": 25000}
                    """)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectHeader().contentTypeCompatibleWith(
                        MediaType.valueOf("application/problem+json")
                )
                .expectBody()
                .jsonPath("$.type").isEqualTo(
                        "https://loans.example/problems/repayment-exceeds-balance"
                );
    }


    @Test
    void creating_a_loan_with_negative_amount_returns_validation_problem() {

        client.post()
                .uri("/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                    {
                        "amount": -5,
                        "currency": "KES",
                        "termMonths": 6
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(
                        MediaType.valueOf("application/problem+json")
                )
                .expectBody()
                .jsonPath("$.type").isEqualTo(
                        "https://loans.example/problems/validation-failed"
                )
                .jsonPath("$.errors[0].field").isEqualTo("amount");
    }

}