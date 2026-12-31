package org.sanmarcux.polleria.ordering.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.sanmarcux.polleria.ordering.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items")
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

    @EntityGraph(attributePaths = "items")
    List<Order> findAllByOrderByIdDesc();

    /** Whoever changes the same order next waits for this transaction to end, and then sees the new status. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findLockedByIdAndCustomerId(Long id, Long customerId);
}
