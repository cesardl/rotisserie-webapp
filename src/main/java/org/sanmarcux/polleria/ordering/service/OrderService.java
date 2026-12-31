package org.sanmarcux.polleria.ordering.service;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.sanmarcux.polleria.catalog.dto.SellableVariant;
import org.sanmarcux.polleria.catalog.service.MenuService;
import org.sanmarcux.polleria.customer.service.CustomerService;
import org.sanmarcux.polleria.ordering.dto.OrderDetails;
import org.sanmarcux.polleria.ordering.dto.OrderRequest;
import org.sanmarcux.polleria.ordering.dto.OrderSummary;
import org.sanmarcux.polleria.ordering.model.Order;
import org.sanmarcux.polleria.ordering.repository.OrderRepository;
import org.sanmarcux.polleria.shared.exception.ConflictException;
import org.sanmarcux.polleria.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every method works on behalf of a signed-in user, who only reaches their own orders. */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final MenuService menu;
    private final CustomerService customers;

    OrderService(OrderRepository orders, MenuService menu, CustomerService customers) {
        this.orders = orders;
        this.menu = menu;
        this.customers = customers;
    }

    /** Sells at the current prices, and only if every product is still on the menu. */
    @Transactional
    public OrderDetails place(long userId, OrderRequest request) {
        var variantIds = request.items().stream().map(OrderRequest.Line::variantId).collect(Collectors.toSet());
        var variants = menu.sellableVariants(variantIds).stream()
                .collect(Collectors.toMap(SellableVariant::id, Function.identity()));
        if (variants.size() < variantIds.size()) {
            throw new ConflictException("Algunos productos de tu pedido ya no están disponibles.");
        }

        var order = new Order(customerId(userId));
        for (var line : request.items()) {
            var variant = variants.get(line.variantId());
            order.add(variant.id(), variant.itemName(), variant.name(), variant.price(), line.quantity());
        }
        return details(orders.save(order));
    }

    /** From the newest to the oldest. */
    @Transactional(readOnly = true)
    public List<OrderSummary> list(long userId) {
        return orders.findByCustomerIdOrderByIdDesc(customerId(userId)).stream()
                .map(order -> new OrderSummary(order.getId(), order.getStatus(), order.getTotalAmount(),
                        order.getCreatedAt()))
                .toList();
    }

    /** The order of another customer is reported as missing, not as forbidden. */
    @Transactional(readOnly = true)
    public OrderDetails find(long userId, long orderId) {
        return orders.findByIdAndCustomerId(orderId, customerId(userId)).map(OrderService::details)
                .orElseThrow(() -> new NotFoundException("No encontramos ese pedido."));
    }

    private long customerId(long userId) {
        return customers.findByUserId(userId).id();
    }

    private static OrderDetails details(Order order) {
        var items = order.getItems().stream()
                .map(item -> new OrderDetails.Item(item.getItemName(), item.getVariantName(), item.getQuantity(),
                        item.getUnitPrice(), item.getSubtotal()))
                .toList();
        return new OrderDetails(order.getId(), order.getStatus(), order.getTotalAmount(), order.getCreatedAt(), items);
    }
}
