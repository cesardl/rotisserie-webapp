package org.sanmarcux.polleria.ordering.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.sanmarcux.polleria.shared.exception.ConflictException;

/** Customers and variants belong to other modules, so they are referenced only by id. */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.RECEIVED;

    private BigDecimal totalAmount = BigDecimal.ZERO;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(Long customerId) {
        this.customerId = customerId;
    }

    /** Adds a line at the current price and updates the total. */
    public void add(Long variantId, String itemName, String variantName, BigDecimal unitPrice, int quantity) {
        var item = new OrderItem(this, variantId, itemName, variantName, unitPrice, quantity);
        items.add(item);
        totalAmount = totalAmount.add(item.getSubtotal());
    }

    /** The only way to change the status, so nobody can skip a step. */
    public void changeTo(OrderStatus next) {
        if (!status.canBecome(next)) {
            throw new ConflictException(
                    "Este pedido no puede pasar a ese estado. Actualiza la página para ver el actual.");
        }
        status = next;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
