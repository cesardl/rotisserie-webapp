package org.sanmarcux.polleria.catalog.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.sanmarcux.polleria.catalog.dto.CategoryView;
import org.sanmarcux.polleria.catalog.dto.MenuItemView;
import org.sanmarcux.polleria.catalog.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Menu", description = "Public")
class MenuController {

    private final MenuService menu;

    MenuController(MenuService menu) {
        this.menu = menu;
    }

    @GetMapping("/categories")
    @Operation(summary = "Active categories, in display order")
    List<CategoryView> categories() {
        return menu.categories();
    }

    @GetMapping("/items")
    @Operation(summary = "Items on sale, in display order",
            description = "Each one includes its active variants. Items without any are left out.")
    List<MenuItemView> items() {
        return menu.items();
    }
}
