package org.sanmarcux.polleria.customer.repository;

import java.util.Optional;
import org.sanmarcux.polleria.customer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserId(Long userId);
}
