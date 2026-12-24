package com.polleria.ordering.dto;

import com.polleria.ordering.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDetails(long id, OrderStatus status, BigDecimal totalAmount, Instant createdAt,
                           List<Item> items) {

    public record Item(String itemName, String variantName, int quantity, BigDecimal unitPrice,
                       BigDecimal subtotal) {
    }
}
