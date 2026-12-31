package org.sanmarcux.polleria.ordering.repository;

import java.util.List;
import org.sanmarcux.polleria.ordering.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items")
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

    @EntityGraph(attributePaths = "items")
    List<Order> findAllByOrderByIdDesc();
}
