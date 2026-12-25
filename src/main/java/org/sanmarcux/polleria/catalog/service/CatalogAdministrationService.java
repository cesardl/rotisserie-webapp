package org.sanmarcux.polleria.catalog.service;

import java.util.List;
import org.sanmarcux.polleria.catalog.dto.CategoryDetails;
import org.sanmarcux.polleria.catalog.dto.CategoryRequest;
import org.sanmarcux.polleria.catalog.dto.MenuItemDetails;
import org.sanmarcux.polleria.catalog.dto.MenuItemRequest;
import org.sanmarcux.polleria.catalog.dto.VariantDetails;
import org.sanmarcux.polleria.catalog.dto.VariantRequest;
import org.sanmarcux.polleria.catalog.model.MenuCategory;
import org.sanmarcux.polleria.catalog.model.MenuItem;
import org.sanmarcux.polleria.catalog.model.MenuItemVariant;
import org.sanmarcux.polleria.catalog.repository.MenuCategoryRepository;
import org.sanmarcux.polleria.catalog.repository.MenuItemRepository;
import org.sanmarcux.polleria.catalog.repository.MenuItemVariantRepository;
import org.sanmarcux.polleria.shared.exception.ConflictException;
import org.sanmarcux.polleria.shared.exception.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Maintains the menu. Nothing is deleted, only deactivated, because past orders refer to it. */
@Service
@Transactional
public class CatalogAdministrationService {

    private final MenuCategoryRepository categories;
    private final MenuItemRepository items;
    private final MenuItemVariantRepository variants;

    CatalogAdministrationService(MenuCategoryRepository categories, MenuItemRepository items,
            MenuItemVariantRepository variants) {
        this.categories = categories;
        this.items = items;
        this.variants = variants;
    }

    @Transactional(readOnly = true)
    public List<CategoryDetails> categories() {
        return categories.findAllByOrderByDisplayOrderAscNameAsc().stream()
                .map(CatalogAdministrationService::details).toList();
    }

    public CategoryDetails createCategory(CategoryRequest request) {
        return save(new MenuCategory(), request);
    }

    public CategoryDetails updateCategory(long id, CategoryRequest request) {
        return save(find(categories, id), request);
    }

    @Transactional(readOnly = true)
    public List<MenuItemDetails> items() {
        return items.findAllByOrderByDisplayOrderAscNameAsc().stream()
                .map(CatalogAdministrationService::details).toList();
    }

    public MenuItemDetails createItem(MenuItemRequest request) {
        return save(new MenuItem(), request);
    }

    public MenuItemDetails updateItem(long id, MenuItemRequest request) {
        return save(find(items, id), request);
    }

    public VariantDetails createVariant(long itemId, VariantRequest request) {
        return save(new MenuItemVariant(find(items, itemId)), request);
    }

    public VariantDetails updateVariant(long id, VariantRequest request) {
        return save(find(variants, id), request);
    }

    private CategoryDetails save(MenuCategory category, CategoryRequest request) {
        category.update(request.name().strip(), request.description(), request.displayOrder(), request.active());
        return details(saveUnique(categories, category));
    }

    private MenuItemDetails save(MenuItem item, MenuItemRequest request) {
        item.update(find(categories, request.categoryId()), request.name().strip(), request.description(),
                request.imageUrl(), request.displayOrder(), request.active());
        return details(saveUnique(items, item));
    }

    private VariantDetails save(MenuItemVariant variant, VariantRequest request) {
        variant.update(request.name().strip(), request.description(), request.price(), request.active());
        return details(saveUnique(variants, variant));
    }

    private static <T> T find(JpaRepository<T, Long> repository, long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ese elemento de la carta no existe."));
    }

    /** The rest is validated before, so the only constraint that can fail is the one on names. */
    private static <T> T saveUnique(JpaRepository<T, Long> repository, T entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Ya existe otro con ese nombre.");
        }
    }

    private static CategoryDetails details(MenuCategory category) {
        return new CategoryDetails(category.getId(), category.getName(), category.getDescription(),
                category.getDisplayOrder(), category.isActive());
    }

    private static MenuItemDetails details(MenuItem item) {
        return new MenuItemDetails(item.getId(), item.getCategory().getId(), item.getName(), item.getDescription(),
                item.getImageUrl(), item.getDisplayOrder(), item.isActive(),
                item.getVariants().stream().map(CatalogAdministrationService::details).toList());
    }

    private static VariantDetails details(MenuItemVariant variant) {
        return new VariantDetails(variant.getId(), variant.getName(), variant.getDescription(), variant.getPrice(),
                variant.isActive());
    }
}
