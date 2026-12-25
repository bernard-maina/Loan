package com.loans.loanapi.controllers;

import com.loans.loanapi.dto.CustomerResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id){
        return new CustomerResponse(id, "Wanjiku");
    }
}
