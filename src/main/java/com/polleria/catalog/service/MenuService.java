package com.polleria.catalog.service;

import com.polleria.catalog.dto.CategoryView;
import com.polleria.catalog.dto.MenuItemView;
import com.polleria.catalog.model.MenuItem;
import com.polleria.catalog.model.MenuItemVariant;
import com.polleria.catalog.repository.MenuCategoryRepository;
import com.polleria.catalog.repository.MenuItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The menu that customers see: only what they can buy right now. */
@Service
@Transactional(readOnly = true)
public class MenuService {

    private final MenuCategoryRepository categories;
    private final MenuItemRepository items;

    MenuService(MenuCategoryRepository categories, MenuItemRepository items) {
        this.categories = categories;
        this.items = items;
    }

    public List<CategoryView> categories() {
        return categories.findByActiveTrueOrderByDisplayOrderAscNameAsc().stream()
                .map(category -> new CategoryView(category.getId(), category.getName(), category.getDescription()))
                .toList();
    }

    public List<MenuItemView> items() {
        return items.findByActiveTrueAndCategoryActiveTrueOrderByDisplayOrderAscNameAsc().stream()
                .map(MenuService::view)
                .filter(item -> !item.variants().isEmpty())
                .toList();
    }

    private static MenuItemView view(MenuItem item) {
        var variants = item.getVariants().stream()
                .filter(MenuItemVariant::isActive)
                .map(variant -> new MenuItemView.Variant(variant.getId(), variant.getName(),
                        variant.getDescription(), variant.getPrice()))
                .toList();
        return new MenuItemView(item.getId(), item.getCategory().getId(), item.getName(), item.getDescription(),
                item.getImageUrl(), variants);
    }
}
