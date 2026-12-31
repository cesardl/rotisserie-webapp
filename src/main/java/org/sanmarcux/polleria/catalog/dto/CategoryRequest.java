package org.sanmarcux.polleria.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lengths match the database. */
public record CategoryRequest(
        @NotBlank @Size(max = 60) String name,
        @Size(max = 255) String description,
        @NotNull @Min(0) @Max(9999) Integer displayOrder,
        @NotNull Boolean active) {
}
