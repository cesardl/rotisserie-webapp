package org.sanmarcux.polleria.catalog.dto;

import java.util.List;

/** An item as the administrator sees it, with all its variants. */
public record MenuItemDetails(long id, long categoryId, String name, String description, String imageUrl,
                              int displayOrder, boolean active, List<VariantDetails> variants) {
}
