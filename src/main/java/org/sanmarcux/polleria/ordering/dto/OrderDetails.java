package org.sanmarcux.polleria.ordering.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.sanmarcux.polleria.ordering.model.OrderStatus;

/** The date is in Peru time. */
public record OrderDetails(long id, OrderStatus status, BigDecimal totalAmount, OffsetDateTime createdAt,
                           List<Item> items) {

    public record Item(String itemName, String variantName, int quantity, BigDecimal unitPrice,
                       BigDecimal subtotal) {
    }
}
