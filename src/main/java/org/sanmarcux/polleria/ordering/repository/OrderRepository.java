package org.sanmarcux.polleria.ordering.repository;

import java.util.List;
import java.util.Optional;
import org.sanmarcux.polleria.ordering.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

    @EntityGraph(attributePaths = "items")
    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    @EntityGraph(attributePaths = "items")
    List<Order> findAllByOrderByIdDesc();
}
