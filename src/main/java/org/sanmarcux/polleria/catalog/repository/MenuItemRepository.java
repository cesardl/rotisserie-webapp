package org.sanmarcux.polleria.catalog.repository;

import java.util.List;
import org.sanmarcux.polleria.catalog.model.MenuItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    @EntityGraph(attributePaths = "variants")
    List<MenuItem> findAllByOrderByDisplayOrderAscNameAsc();

    /** The variants come loaded, including the inactive ones. */
    @EntityGraph(attributePaths = "variants")
    List<MenuItem> findByActiveTrueAndCategoryActiveTrueOrderByDisplayOrderAscNameAsc();
}
