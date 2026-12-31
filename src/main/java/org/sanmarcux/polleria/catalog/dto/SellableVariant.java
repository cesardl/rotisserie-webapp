package org.sanmarcux.polleria.catalog.dto;

import java.math.BigDecimal;

/** What the ordering module needs to sell a variant. */
public record SellableVariant(long id, String itemName, String name, BigDecimal price) {
}
