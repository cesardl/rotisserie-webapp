package org.sanmarcux.polleria.ordering.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.sanmarcux.polleria.ordering.model.OrderStatus;

/**
 * The statuses and the first two amounts cover every order; the rest, only the last days. The confirmed amount is
 * that of the paid orders. "ordersByHour" has 24 numbers, from midnight on.
 */
public record OrderStatistics(List<StatusTotal> statuses, BigDecimal totalAmount, BigDecimal confirmedAmount,
                              List<Day> days, List<Long> ordersByHour, List<Product> products) {

    public record StatusTotal(OrderStatus status, long orders, BigDecimal amount) {
    }

    public record Day(LocalDate date, long orders, BigDecimal amount) {
    }

    public record Product(String name, long units) {
    }
}
