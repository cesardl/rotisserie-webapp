package com.polleria.catalog;

import static com.polleria.Accounts.PASSWORD;
import static com.polleria.Csrf.csrf;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.polleria.Accounts;
import com.polleria.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** The tables are empty before each test, so the first category, item and variant have the id 1. */
@IntegrationTest
class CatalogAdministrationTest {

    private static final String CATEGORY = """
            {"name": "Pollos", "description": "Al carbón", "displayOrder": 1, "active": true}""";
    private static final String ITEM = """
            {"categoryId": 1, "name": "Pollo a la brasa", "description": "Con papas",
             "imageUrl": "/img/menu/pollo.svg", "displayOrder": 1, "active": true}""";
    private static final String VARIANT = """
            {"name": "Medio pollo", "description": "Para 2", "price": 42.90, "active": true}""";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    private MockHttpSession admin;

    @BeforeEach
    void logInAsAdministrator() throws Exception {
        Accounts.register(mvc, "admin@example.com");
        jdbc.sql("UPDATE app_user SET role_id = (SELECT id FROM role WHERE name = 'ADMIN')").update();
        admin = Accounts.session(mvc, "admin@example.com");
    }

    @Test
    void whatTheAdministratorCreatesIsOnTheMenu() throws Exception {
        createEverything();

        mvc.perform(get("/api/catalog/categories")).andExpect(jsonPath("$[0].name").value("Pollos"));
        mvc.perform(get("/api/catalog/items"))
                .andExpect(jsonPath("$[0].name").value("Pollo a la brasa"))
                .andExpect(jsonPath("$[0].imageUrl").value("/img/menu/pollo.svg"))
                .andExpect(jsonPath("$[0].variants[0].name").value("Medio pollo"))
                .andExpect(jsonPath("$[0].variants[0].price").value(42.90));
    }

    @Test
    void updatesEveryField() throws Exception {
        createEverything();
        create("/categories", CATEGORY.replace("Pollos", "Parrillas")).andExpect(status().isCreated());

        update("/categories/1", """
                {"name": "Brasas", "description": null, "displayOrder": 7, "active": false}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Brasas"))
                .andExpect(jsonPath("$.description").isEmpty())
                .andExpect(jsonPath("$.displayOrder").value(7))
                .andExpect(jsonPath("$.active").value(false));
        update("/items/1", """
                {"categoryId": 2, "name": "Pollo", "description": null, "imageUrl": "https://example.com/pollo.jpg",
                 "displayOrder": 3, "active": false}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(2))
                .andExpect(jsonPath("$.name").value("Pollo"))
                .andExpect(jsonPath("$.imageUrl").value("https://example.com/pollo.jpg"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.variants", hasSize(1)));
        update("/variants/1", """
                {"name": "1/2 pollo", "description": null, "price": 45.5, "active": false}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("1/2 pollo"))
                .andExpect(jsonPath("$.price").value(45.5))
                .andExpect(jsonPath("$.active").value(false));
    }

    @ParameterizedTest
    @MethodSource
    void deactivatingTakesItOffTheMenuButKeepsIt(String path, String body) throws Exception {
        createEverything();

        update(path, body.replace("\"active\": true", "\"active\": false")).andExpect(status().isOk());

        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$", empty()));
        mvc.perform(get("/api/admin/catalog/categories").session(admin)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/admin/catalog/items").session(admin))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].variants", hasSize(1)));

        update(path, body).andExpect(status().isOk());
        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$", hasSize(1)));
    }

    @ParameterizedTest
    @MethodSource
    void rejectsRepeatedNames(String path, String body) throws Exception {
        createEverything();

        create(path, body)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe otro con ese nombre."));
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '`', value = {
            "name, null", "name, ` \"  \"`", "displayOrder, null", "displayOrder, -1", "active, null"})
    void validatesCategories(String field, String value) throws Exception {
        expectInvalid("/categories", CATEGORY, field, value);
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '`', value = {
            "name, null", "categoryId, null", "displayOrder, null", "active, null",
            "imageUrl, \"javascript:alert(1)\"", "imageUrl, \"http://example.com/a.jpg\""})
    void validatesItems(String field, String value) throws Exception {
        create("/categories", CATEGORY);

        expectInvalid("/items", ITEM, field, value);
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '`', value = {
            "name, null", "price, null", "price, 0", "price, -5", "price, 10.999", "price, 1000000", "active, null"})
    void validatesVariants(String field, String value) throws Exception {
        create("/categories", CATEGORY);
        create("/items", ITEM);

        expectInvalid("/items/1/variants", VARIANT, field, value);
    }

    @Test
    void whatDoesNotExistIsNotFound() throws Exception {
        update("/categories/99", CATEGORY).andExpect(status().isNotFound());
        update("/items/99", ITEM).andExpect(status().isNotFound());
        update("/variants/99", VARIANT).andExpect(status().isNotFound());
        create("/items/99/variants", VARIANT).andExpect(status().isNotFound());
        create("/items", ITEM).andExpect(status().isNotFound()); // there is no category 1
    }

    @ParameterizedTest
    @CsvSource({"GET, /categories", "POST, /categories", "PUT, /categories/1", "GET, /items", "POST, /items",
            "PUT, /items/1", "POST, /items/1/variants", "PUT, /variants/1"})
    void onlyTheAdministratorIsAllowed(String method, String path) throws Exception {
        var customer = Accounts.customer(mvc, "ana@example.com");
        var request = MockMvcRequestBuilders.request(HttpMethod.valueOf(method), "/api/admin/catalog" + path)
                .with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}");

        mvc.perform(request).andExpect(status().isUnauthorized());
        mvc.perform(request.session(customer)).andExpect(status().isForbidden());
    }

    @Test
    void theAdministratorIsNotACustomer() throws Exception {
        mvc.perform(get("/api/orders").session(admin)).andExpect(status().isForbidden());
    }

    static Stream<Arguments> deactivatingTakesItOffTheMenuButKeepsIt() {
        return Stream.of(arguments("/categories/1", CATEGORY), arguments("/items/1", ITEM),
                arguments("/variants/1", VARIANT));
    }

    static Stream<Arguments> rejectsRepeatedNames() {
        return Stream.of(arguments("/categories", CATEGORY), arguments("/items", ITEM),
                arguments("/items/1/variants", VARIANT));
    }

    private void createEverything() throws Exception {
        create("/categories", CATEGORY).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        create("/items", ITEM).andExpect(status().isCreated()).andExpect(jsonPath("$.variants", empty()));
        create("/items/1/variants", VARIANT).andExpect(status().isCreated());
    }

    private void expectInvalid(String path, String body, String field, String value) throws Exception {
        create(path, body.replaceFirst("(\"" + field + "\": )(\"[^\"]*\"|[^,}]+)", "$1" + value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).isNotEmpty());
    }

    private ResultActions create(String path, String body) throws Exception {
        return mvc.perform(post("/api/admin/catalog" + path).with(csrf()).session(admin)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions update(String path, String body) throws Exception {
        return mvc.perform(put("/api/admin/catalog" + path).with(csrf()).session(admin)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
