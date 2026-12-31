package org.sanmarcux.polleria.ordering.service;

import java.util.List;
import java.util.stream.Collectors;
import org.sanmarcux.polleria.customer.service.CustomerService;
import org.sanmarcux.polleria.ordering.dto.CustomerOrder;
import org.sanmarcux.polleria.ordering.model.Order;
import org.sanmarcux.polleria.ordering.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The orders of every customer, only to look at them. Customers go through {@link OrderService}. */
@Service
@Transactional(readOnly = true)
public class OrderAdministrationService {

    private final OrderRepository orders;
    private final CustomerService customers;

    OrderAdministrationService(OrderRepository orders, CustomerService customers) {
        this.orders = orders;
        this.customers = customers;
    }

    /** From the newest to the oldest. It loads all of them, so it needs pages once there are many. */
    public List<CustomerOrder> list() {
        var all = orders.findAllByOrderByIdDesc();
        var contacts = customers.contacts(all.stream().map(Order::getCustomerId).collect(Collectors.toSet()));
        return all.stream()
                .map(order -> new CustomerOrder(OrderService.details(order), contacts.get(order.getCustomerId())))
                .toList();
    }
}
