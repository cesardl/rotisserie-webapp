package org.sanmarcux.polleria.ordering;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.ordering.model.Order;
import org.sanmarcux.polleria.ordering.model.OrderItem;

class OrderAmountsTest {

    private final Order order = new Order(1L);

    @Test
    void theTotalIsTheSumOfTheSubtotals() {
        order.add(1L, "Pollo a la brasa", "Medio pollo", new BigDecimal("42.90"), 2);
        order.add(2L, "Chicha morada", "Vaso", new BigDecimal("6.90"), 3);

        assertThat(order.getItems()).extracting(OrderItem::getSubtotal)
                .containsExactly(new BigDecimal("85.80"), new BigDecimal("20.70"));
        assertThat(order.getTotalAmount()).isEqualTo("106.50");
    }

    /** With double, 0.10 three times is 0.30000000000000004. */
    @Test
    void centsAreExact() {
        order.add(1L, "Crema extra", "Ají", new BigDecimal("0.10"), 3);
        order.add(2L, "Crema extra", "Huacatay", new BigDecimal("0.20"), 1);

        assertThat(order.getTotalAmount()).isEqualTo("0.50");
    }

    @Test
    void theSameVariantCanBeInSeveralLines() {
        order.add(1L, "Pollo a la brasa", "Medio pollo", new BigDecimal("42.90"), 1);
        order.add(1L, "Pollo a la brasa", "Medio pollo", new BigDecimal("42.90"), 1);

        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getTotalAmount()).isEqualTo("85.80");
    }
}
