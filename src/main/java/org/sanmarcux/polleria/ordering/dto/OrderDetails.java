package org.sanmarcux.polleria.ordering.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.sanmarcux.polleria.ordering.model.OrderStatus;

public record OrderDetails(long id, OrderStatus status, BigDecimal totalAmount, Instant createdAt,
                           List<Item> items) {

    public record Item(String itemName, String variantName, int quantity, BigDecimal unitPrice,
                       BigDecimal subtotal) {
    }
}
