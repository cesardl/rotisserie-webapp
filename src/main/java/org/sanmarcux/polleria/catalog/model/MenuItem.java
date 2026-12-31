package org.sanmarcux.polleria.catalog.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

/** Something on the menu, such as "Pollo a la brasa". Customers buy one of its variants. */
@Entity
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private MenuCategory category;

    private String name;

    private String description;

    private String imageUrl;

    private int displayOrder;

    private boolean active;

    @OneToMany(mappedBy = "item")
    @OrderBy("price, id")
    private List<MenuItemVariant> variants = new ArrayList<>();

    public MenuItem() {
    }

    public void update(MenuCategory category, String name, String description, String imageUrl, int displayOrder,
            boolean active) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public MenuCategory getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public List<MenuItemVariant> getVariants() {
        return variants;
    }
}
