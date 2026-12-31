package org.sanmarcux.polleria.customer.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.sanmarcux.polleria.customer.dto.CustomerProfile;
import org.sanmarcux.polleria.customer.dto.CustomerRegistration;
import org.sanmarcux.polleria.customer.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers")
class CustomerController {

    private final CustomerService customers;

    CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register", description = "Public. It does not log in. 409 if the email has an account.")
    CustomerProfile register(@Valid @RequestBody CustomerRegistration registration) {
        return customers.register(registration);
    }

    @GetMapping("/me")
    @Operation(summary = "The signed-in customer", description = "What they registered, except the password.")
    CustomerProfile me(Principal user) {
        return customers.findByUserId(Long.parseLong(user.getName()));
    }
}
