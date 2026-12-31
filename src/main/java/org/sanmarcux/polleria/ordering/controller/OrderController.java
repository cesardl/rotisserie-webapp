package org.sanmarcux.polleria.ordering.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.sanmarcux.polleria.ordering.dto.OrderDetails;
import org.sanmarcux.polleria.ordering.dto.OrderRequest;
import org.sanmarcux.polleria.ordering.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "For customers, who only see their own")
class OrderController {

    private final OrderService orders;

    OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Place an order", description = """
            The request has no prices: the server applies the current ones. 409 if a product left the menu.""")
    OrderDetails place(Principal user, @Valid @RequestBody OrderRequest request) {
        return orders.place(id(user), request);
    }

    @GetMapping
    @Operation(summary = "Order history with the items, newest first")
    List<OrderDetails> list(Principal user) {
        return orders.list(id(user));
    }

    @PostMapping("/{orderId}/rejection")
    @Operation(summary = "Reject an order", description = "At any moment before it is paid. Later, it is a 409.")
    OrderDetails reject(Principal user, @PathVariable long orderId) {
        return orders.reject(id(user), orderId);
    }

    private static long id(Principal user) {
        return Long.parseLong(user.getName());
    }
}
