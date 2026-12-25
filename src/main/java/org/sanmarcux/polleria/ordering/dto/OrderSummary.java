package org.sanmarcux.polleria.ordering.dto;

import java.math.BigDecimal;
import java.time.Instant;
import org.sanmarcux.polleria.ordering.model.OrderStatus;

public record OrderSummary(long id, OrderStatus status, BigDecimal totalAmount, Instant createdAt) {
}
