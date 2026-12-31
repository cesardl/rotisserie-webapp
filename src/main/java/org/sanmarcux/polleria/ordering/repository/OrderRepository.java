package org.sanmarcux.polleria.ordering.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.sanmarcux.polleria.ordering.dto.OrderStatistics;
import org.sanmarcux.polleria.ordering.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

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

    /** Without the statuses that have no orders. */
    @Query("""
            SELECT new org.sanmarcux.polleria.ordering.dto.OrderStatistics$StatusTotal(
                o.status, COUNT(o), SUM(o.totalAmount))
            FROM Order o
            GROUP BY o.status""")
    List<OrderStatistics.StatusTotal> totalsByStatus();

    List<Order> findByCreatedAtGreaterThanEqual(Instant start);

    /** The first five, by units. */
    @Query("""
            SELECT new org.sanmarcux.polleria.ordering.dto.OrderStatistics$Product(i.itemName, SUM(i.quantity))
            FROM OrderItem i
            WHERE i.order.createdAt >= :start
            GROUP BY i.itemName
            ORDER BY SUM(i.quantity) DESC, i.itemName
            LIMIT 5""")
    List<OrderStatistics.Product> mostOrderedProducts(Instant start);
}
