package org.sanmarcux.polleria.ordering;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.sanmarcux.polleria.ordering.model.OrderStatus.DELIVERED;
import static org.sanmarcux.polleria.ordering.model.OrderStatus.PAID;
import static org.sanmarcux.polleria.ordering.model.OrderStatus.PROCESSING;
import static org.sanmarcux.polleria.ordering.model.OrderStatus.RECEIVED;
import static org.sanmarcux.polleria.ordering.model.OrderStatus.REJECTED;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.ordering.model.Order;
import org.sanmarcux.polleria.ordering.model.OrderStatus;
import org.sanmarcux.polleria.shared.exception.ConflictException;

class OrderStatusTest {

    @Test
    void ordersGoOneStepAtATimeAndCanBeRejectedUntilTheyArePaid() {
        assertThat(after(RECEIVED)).containsExactly(PROCESSING, REJECTED);
        assertThat(after(PROCESSING)).containsExactly(DELIVERED, REJECTED);
        assertThat(after(DELIVERED)).containsExactly(PAID, REJECTED);
    }

    @Test
    void paidAndRejectedOrdersDoNotChange() {
        assertThat(after(PAID)).isEmpty();
        assertThat(after(REJECTED)).isEmpty();
    }

    @Test
    void anOrderKeepsItsStatusWhenTheChangeIsNotAllowed() {
        var order = new Order(1L);

        assertThatThrownBy(() -> order.changeTo(PAID)).isInstanceOf(ConflictException.class);

        assertThat(order.getStatus()).isEqualTo(RECEIVED);
    }

    private static List<OrderStatus> after(OrderStatus status) {
        return Arrays.stream(OrderStatus.values()).filter(status::canBecome).toList();
    }
}
