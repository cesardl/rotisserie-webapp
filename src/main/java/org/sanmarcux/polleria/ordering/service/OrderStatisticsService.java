package org.sanmarcux.polleria.ordering.service;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.sanmarcux.polleria.ordering.dto.OrderStatistics;
import org.sanmarcux.polleria.ordering.dto.OrderStatistics.Day;
import org.sanmarcux.polleria.ordering.dto.OrderStatistics.StatusTotal;
import org.sanmarcux.polleria.ordering.model.Order;
import org.sanmarcux.polleria.ordering.model.OrderStatus;
import org.sanmarcux.polleria.ordering.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The figures of the dashboard, with the days and hours of Peru. Rejected orders count too: they were placed. */
@Service
public class OrderStatisticsService {

    private static final int DAYS = 30;

    private final OrderRepository orders;

    OrderStatisticsService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public OrderStatistics calculate() {
        var today = LocalDate.now(OrderService.PERU);
        var firstDay = today.minusDays(DAYS - 1L);
        var start = firstDay.atStartOfDay(OrderService.PERU).toInstant();

        var statuses = orders.totalsByStatus().stream().sorted(Comparator.comparing(StatusTotal::status)).toList();
        var paid = statuses.stream().filter(total -> total.status() == OrderStatus.PAID);

        // ponytail: groups them here, which takes 0.3 s with 30,000 orders. With many more, group them in SQL.
        var recent = orders.findByCreatedAtGreaterThanEqual(start);
        var byDay = recent.stream().collect(groupingBy(
                order -> order.getCreatedAt().atZone(OrderService.PERU).toLocalDate()));
        var days = firstDay.datesUntil(today.plusDays(1))
                .map(date -> day(date, byDay.getOrDefault(date, List.of())))
                .toList();
        var byHour = recent.stream().collect(groupingBy(
                order -> order.getCreatedAt().atZone(OrderService.PERU).getHour(), counting()));
        var ordersByHour = IntStream.range(0, 24).mapToObj(hour -> byHour.getOrDefault(hour, 0L)).toList();

        return new OrderStatistics(
                statuses,
                sum(statuses.stream().map(StatusTotal::amount)),
                sum(paid.map(StatusTotal::amount)),
                days,
                ordersByHour,
                orders.mostOrderedProducts(start));
    }

    private static Day day(LocalDate date, List<Order> placed) {
        return new Day(date, placed.size(), sum(placed.stream().map(Order::getTotalAmount)));
    }

    private static BigDecimal sum(Stream<BigDecimal> amounts) {
        return amounts.reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
