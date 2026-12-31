package org.sanmarcux.polleria.catalog.repository;

import java.util.List;
import org.sanmarcux.polleria.catalog.model.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findAllByOrderByDisplayOrderAscNameAsc();

    List<MenuCategory> findByActiveTrueOrderByDisplayOrderAscNameAsc();
}
