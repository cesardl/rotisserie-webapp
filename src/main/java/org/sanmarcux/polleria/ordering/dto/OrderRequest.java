package org.sanmarcux.polleria.ordering.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Carries no prices on purpose: they always come from the catalog. */
public record OrderRequest(@NotEmpty @Size(max = 50) List<@NotNull @Valid Line> items) {

    public record Line(@NotNull Long variantId, @NotNull @Min(1) @Max(50) Integer quantity) {
    }
}
