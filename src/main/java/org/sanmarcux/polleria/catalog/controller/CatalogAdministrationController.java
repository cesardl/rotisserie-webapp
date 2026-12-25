package org.sanmarcux.polleria.catalog.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.sanmarcux.polleria.catalog.dto.CategoryDetails;
import org.sanmarcux.polleria.catalog.dto.CategoryRequest;
import org.sanmarcux.polleria.catalog.dto.MenuItemDetails;
import org.sanmarcux.polleria.catalog.dto.MenuItemRequest;
import org.sanmarcux.polleria.catalog.dto.VariantDetails;
import org.sanmarcux.polleria.catalog.dto.VariantRequest;
import org.sanmarcux.polleria.catalog.service.CatalogAdministrationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** SecurityConfig limits everything under /api/admin to the administrator. */
@RestController
@RequestMapping("/api/admin/catalog")
@Tag(name = "Catalog administration", description = "Only for the administrator. A PUT replaces every field, "
        + "including \"active\", which shows or hides it on the menu. 409 when the name is taken.")
class CatalogAdministrationController {

    private final CatalogAdministrationService catalog;

    CatalogAdministrationController(CatalogAdministrationService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/categories")
    @Operation(summary = "Every category, also inactive")
    List<CategoryDetails> categories() {
        return catalog.categories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a category")
    CategoryDetails createCategory(@Valid @RequestBody CategoryRequest request) {
        return catalog.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update a category")
    CategoryDetails updateCategory(@PathVariable long id, @Valid @RequestBody CategoryRequest request) {
        return catalog.updateCategory(id, request);
    }

    @GetMapping("/items")
    @Operation(summary = "Every item with its variants, also inactive")
    List<MenuItemDetails> items() {
        return catalog.items();
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an item", description = "It appears on the menu once it has an active variant.")
    MenuItemDetails createItem(@Valid @RequestBody MenuItemRequest request) {
        return catalog.createItem(request);
    }

    @PutMapping("/items/{id}")
    @Operation(summary = "Update an item")
    MenuItemDetails updateItem(@PathVariable long id, @Valid @RequestBody MenuItemRequest request) {
        return catalog.updateItem(id, request);
    }

    @PostMapping("/items/{itemId}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a variant to an item")
    VariantDetails createVariant(@PathVariable long itemId, @Valid @RequestBody VariantRequest request) {
        return catalog.createVariant(itemId, request);
    }

    @PutMapping("/variants/{id}")
    @Operation(summary = "Update a variant or its price", description = "Orders already placed keep their price.")
    VariantDetails updateVariant(@PathVariable long id, @Valid @RequestBody VariantRequest request) {
        return catalog.updateVariant(id, request);
    }
}
