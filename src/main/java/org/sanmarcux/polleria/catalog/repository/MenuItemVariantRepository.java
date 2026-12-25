package org.sanmarcux.polleria.catalog.repository;

import java.util.Collection;
import java.util.List;
import org.sanmarcux.polleria.catalog.dto.SellableVariant;
import org.sanmarcux.polleria.catalog.model.MenuItemVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MenuItemVariantRepository extends JpaRepository<MenuItemVariant, Long> {

    /** Leaves out the variants that are not on the menu. */
    @Query("""
            SELECT new org.sanmarcux.polleria.catalog.dto.SellableVariant(v.id, i.name, v.name, v.price)
            FROM MenuItemVariant v JOIN v.item i JOIN i.category c
            WHERE v.id IN :ids AND v.active AND i.active AND c.active""")
    List<SellableVariant> findSellable(Collection<Long> ids);
}
