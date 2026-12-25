package org.sanmarcux.polleria.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.sql.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Fails when a migration makes the sample menu out of date. */
@IntegrationTest
class SampleMenuTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void loadTheSampleMenu() {
        jdbc.execute((Connection connection) -> {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/sample/R__sample_menu.sql"));
            return null;
        });
    }

    @Test
    void everythingIsOnTheMenu() throws Exception {
        mvc.perform(get("/api/catalog/categories")).andExpect(jsonPath("$", hasSize(5)));
        mvc.perform(get("/api/catalog/items"))
                .andExpect(jsonPath("$", hasSize(14)))
                .andExpect(jsonPath("$[*].variants[*]", hasSize(30)));
    }

    @Test
    void canBeLoadedAgainWithoutLosingChanges() {
        jdbc.update("UPDATE menu_item_variant SET price = 1 WHERE name = 'Pollo entero'");

        loadTheSampleMenu();

        assertThat(jdbc.queryForObject("SELECT count(*) FROM menu_item_variant", Long.class)).isEqualTo(30);
        assertThat(jdbc.queryForObject("SELECT price FROM menu_item_variant WHERE name = 'Pollo entero'",
                Long.class)).isEqualTo(1);
    }
}
