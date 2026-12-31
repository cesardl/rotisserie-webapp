package org.sanmarcux.polleria.catalog.service;

import java.util.Collection;
import java.util.List;
import org.sanmarcux.polleria.catalog.dto.CategoryView;
import org.sanmarcux.polleria.catalog.dto.MenuItemView;
import org.sanmarcux.polleria.catalog.dto.SellableVariant;
import org.sanmarcux.polleria.catalog.model.MenuItem;
import org.sanmarcux.polleria.catalog.model.MenuItemVariant;
import org.sanmarcux.polleria.catalog.repository.MenuCategoryRepository;
import org.sanmarcux.polleria.catalog.repository.MenuItemRepository;
import org.sanmarcux.polleria.catalog.repository.MenuItemVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The menu that customers see: only what they can buy right now. */
@Service
@Transactional(readOnly = true)
public class MenuService {

    private final MenuCategoryRepository categories;
    private final MenuItemRepository items;
    private final MenuItemVariantRepository variants;

    MenuService(MenuCategoryRepository categories, MenuItemRepository items, MenuItemVariantRepository variants) {
        this.categories = categories;
        this.items = items;
        this.variants = variants;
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

    /** Returns the current price of each variant, without those that are not on the menu. */
    public List<SellableVariant> sellableVariants(Collection<Long> ids) {
        return variants.findSellable(ids);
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
