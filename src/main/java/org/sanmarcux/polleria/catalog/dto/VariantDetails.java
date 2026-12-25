package org.sanmarcux.polleria.catalog.dto;

import java.math.BigDecimal;

/** A variant as the administrator sees it. */
public record VariantDetails(long id, String name, String description, BigDecimal price, boolean active) {
}
