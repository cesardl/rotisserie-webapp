package org.sanmarcux.polleria.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

/** An item as customers see it. It has at least one variant, from the cheapest to the most expensive. */
public record MenuItemView(long id, long categoryId, String name, String description, String imageUrl,
                           List<Variant> variants) {

    public record Variant(long id, String name, String description, BigDecimal price) {
    }
}
