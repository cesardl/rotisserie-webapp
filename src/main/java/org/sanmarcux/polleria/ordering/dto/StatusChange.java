package org.sanmarcux.polleria.ordering.dto;

import jakarta.validation.constraints.NotNull;
import org.sanmarcux.polleria.ordering.model.OrderStatus;

public record StatusChange(@NotNull OrderStatus status) {
}
