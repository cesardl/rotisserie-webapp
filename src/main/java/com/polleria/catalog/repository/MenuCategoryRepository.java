package com.polleria.catalog.repository;

import com.polleria.catalog.model.MenuCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findAllByOrderByDisplayOrderAscNameAsc();

    List<MenuCategory> findByActiveTrueOrderByDisplayOrderAscNameAsc();
}
