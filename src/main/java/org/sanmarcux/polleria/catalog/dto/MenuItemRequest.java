package org.sanmarcux.polleria.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The image is the address of an existing one, here or on another site. */
public record MenuItemRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 80) String name,
        @Size(max = 500) String description,
        @Size(max = 500) @Pattern(regexp = "(https:/|/img)/\\S+", message = "debe empezar con https:// o /img/")
        String imageUrl,
        @NotNull @Min(0) @Max(9999) Integer displayOrder,
        @NotNull Boolean active) {
}
