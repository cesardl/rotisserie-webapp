package org.sanmarcux.polleria.ordering.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

/** Keeps the names and the price of the moment of the order. */
@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    private Long menuItemVariantId;

    private String itemName;

    private String variantName;

    private int quantity;

    private BigDecimal unitPrice;

    private BigDecimal subtotal;

    protected OrderItem() {
    }

    OrderItem(Order order, Long menuItemVariantId, String itemName, String variantName, BigDecimal unitPrice,
            int quantity) {
        this.order = order;
        this.menuItemVariantId = menuItemVariantId;
        this.itemName = itemName;
        this.variantName = variantName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String getItemName() {
        return itemName;
    }

    public String getVariantName() {
        return variantName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
