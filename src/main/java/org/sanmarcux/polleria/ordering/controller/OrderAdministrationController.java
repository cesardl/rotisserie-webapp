package org.sanmarcux.polleria.ordering.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.sanmarcux.polleria.ordering.dto.CustomerOrder;
import org.sanmarcux.polleria.ordering.service.OrderAdministrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SecurityConfig limits everything under /api/admin to the administrator. */
@RestController
@RequestMapping("/api/admin/orders")
@Tag(name = "Order administration", description = "Only for the administrator, who cannot change the orders")
class OrderAdministrationController {

    private final OrderAdministrationService orders;

    OrderAdministrationController(OrderAdministrationService orders) {
        this.orders = orders;
    }

    @GetMapping
    @Operation(summary = "Every order with its items and customer, newest first")
    List<CustomerOrder> list() {
        return orders.list();
    }
}
