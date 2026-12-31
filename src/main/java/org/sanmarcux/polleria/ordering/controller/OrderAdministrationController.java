package org.sanmarcux.polleria.ordering.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.sanmarcux.polleria.ordering.dto.CustomerOrder;
import org.sanmarcux.polleria.ordering.dto.OrderDetails;
import org.sanmarcux.polleria.ordering.dto.StatusChange;
import org.sanmarcux.polleria.ordering.service.OrderAdministrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** SecurityConfig limits everything under /api/admin to the administrator. */
@RestController
@RequestMapping("/api/admin/orders")
@Tag(name = "Order administration", description = "Only for the administrator. The content of an order never changes")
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

    @PutMapping("/{id}/status")
    @Operation(summary = "Change the status of an order", description = """
            One step at a time: RECEIVED, PROCESSING, DELIVERED, PAID. REJECTED is possible at any moment before PAID.
            Any other change is a 409.""")
    OrderDetails changeStatus(@PathVariable long id, @Valid @RequestBody StatusChange change) {
        return orders.changeStatus(id, change.status());
    }
}
