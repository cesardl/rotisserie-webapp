package org.sanmarcux.polleria.customer.service;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import org.sanmarcux.polleria.customer.dto.CustomerContact;
import org.sanmarcux.polleria.customer.dto.CustomerProfile;
import org.sanmarcux.polleria.customer.dto.CustomerRegistration;
import org.sanmarcux.polleria.customer.model.Customer;
import org.sanmarcux.polleria.customer.repository.CustomerRepository;
import org.sanmarcux.polleria.identity.service.AccountService;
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
        return customers.findByUserId(userId).map(this::profile).orElseThrow();
    }

    /** The contacts of several customers by customer id, in a single query. */
    @Transactional(readOnly = true)
    public Map<Long, CustomerContact> contacts(Collection<Long> ids) {
        return customers.findAllById(ids).stream().collect(Collectors.toMap(Customer::getId, customer ->
                new CustomerContact(customer.getFirstName(), customer.getLastName(), customer.getPhoneNumber())));
    }

    private CustomerProfile profile(Customer customer) {
        return new CustomerProfile(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getPhoneNumber(), accounts.emailOf(customer.getUserId()));
    }
}
