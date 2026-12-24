package com.polleria.customer.service;

import com.polleria.customer.dto.CustomerProfile;
import com.polleria.customer.dto.CustomerRegistration;
import com.polleria.customer.model.Customer;
import com.polleria.customer.repository.CustomerRepository;
import com.polleria.identity.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final AccountService accounts;

    CustomerService(CustomerRepository customers, AccountService accounts) {
        this.customers = customers;
        this.accounts = accounts;
    }

    /** Creates the account and the profile together, or neither. */
    @Transactional
    public CustomerProfile register(CustomerRegistration registration) {
        var userId = accounts.createCustomerAccount(registration.email(), registration.password());
        return profile(customers.save(new Customer(userId, registration.firstName().strip(),
                registration.lastName().strip(), registration.phoneNumber())));
    }

    @Transactional(readOnly = true)
    public CustomerProfile findByUserId(long userId) {
        return customers.findByUserId(userId).map(CustomerService::profile).orElseThrow();
    }

    private static CustomerProfile profile(Customer customer) {
        return new CustomerProfile(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getPhoneNumber());
    }
}
