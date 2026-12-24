package com.polleria.ordering.dto;

import com.polleria.ordering.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummary(long id, OrderStatus status, BigDecimal totalAmount, Instant createdAt) {
}
