package org.sanmarcux.polleria.catalog;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class MenuTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void insertASmallMenu() {
        jdbc.sql("""
                INSERT INTO menu_category (id, name, description, display_order, active)
                VALUES (1, 'Bebidas', NULL, 2, TRUE), (2, 'Pollos', 'Al carbón', 1, TRUE)""").update();
        jdbc.sql("""
                INSERT INTO menu_item (id, category_id, name, description, image_url, display_order, active)
                VALUES (1, 2, 'Pollo a la brasa', 'Con papas', '/img/menu/pollo.svg', 1, TRUE),
                       (2, 1, 'Chicha morada', NULL, NULL, 2, TRUE)""").update();
        jdbc.sql("""
                INSERT INTO menu_item_variant (id, menu_item_id, name, description, price, active)
                VALUES (1, 1, 'Pollo entero', 'Para 4', 74.90, TRUE), (2, 1, 'Medio pollo', NULL, 42.90, TRUE),
                       (3, 2, 'Vaso', NULL, 6.90, TRUE)""").update();
    }

    @Test
    void anyoneSeesTheCategoriesInDisplayOrder() throws Exception {
        mvc.perform(get("/api/catalog/categories"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [{"id": 2, "name": "Pollos", "description": "Al carbón"},
                         {"id": 1, "name": "Bebidas", "description": null}]""", JsonCompareMode.STRICT));
    }

    @Test
    void anyoneSeesTheItemsWithTheirVariantsFromTheCheapest() throws Exception {
        mvc.perform(get("/api/catalog/items"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [{"id": 1, "categoryId": 2, "name": "Pollo a la brasa", "description": "Con papas",
                          "imageUrl": "/img/menu/pollo.svg", "variants": [
                             {"id": 2, "name": "Medio pollo", "description": null, "price": 42.90},
                             {"id": 1, "name": "Pollo entero", "description": "Para 4", "price": 74.90}]},
                         {"id": 2, "categoryId": 1, "name": "Chicha morada", "description": null,
                          "imageUrl": null, "variants": [
                             {"id": 3, "name": "Vaso", "description": null, "price": 6.90}]}]""",
                        JsonCompareMode.STRICT));
    }

    @Test
    void inactiveVariantsAreNotOnTheMenu() throws Exception {
        jdbc.sql("UPDATE menu_item_variant SET active = FALSE WHERE id = 1").update();

        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$[0].variants[*].id", contains(2)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "UPDATE menu_item SET active = FALSE WHERE id = 1",
            "UPDATE menu_category SET active = FALSE WHERE id = 2",
            "UPDATE menu_item_variant SET active = FALSE WHERE menu_item_id = 1"})
    void anItemLeavesTheMenuWithItsCategoryOrItsLastVariant(String change) throws Exception {
        jdbc.sql(change).update();

        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$[*].id", contains(2)));
    }

    @Test
    void inactiveCategoriesAreHidden() throws Exception {
        jdbc.sql("UPDATE menu_category SET active = FALSE").update();

        mvc.perform(get("/api/catalog/categories")).andExpect(jsonPath("$", empty()));
        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$", empty()));
    }
}
