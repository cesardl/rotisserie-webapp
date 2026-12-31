package org.sanmarcux.polleria.ordering;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class OrderTest {

    private static final int WHOLE = 1;
    private static final int HALF = 2;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private MockHttpSession ana;

    @BeforeEach
    void insertAMenuAndACustomer() throws Exception {
        jdbc.sql("INSERT INTO menu_category (id, name, display_order, active) VALUES (1, 'Pollos', 1, TRUE)").update();
        jdbc.sql("""
                INSERT INTO menu_item (id, category_id, name, display_order, active)
                VALUES (1, 1, 'Pollo a la brasa', 1, TRUE)""").update();
        jdbc.sql("""
                INSERT INTO menu_item_variant (id, menu_item_id, name, price, active)
                VALUES (1, 1, 'Pollo entero', 74.90, TRUE), (2, 1, 'Medio pollo', 42.35, TRUE)""").update();
        ana = Accounts.customer(mvc, "ana@example.com");
    }

    @Test
    void calculatesTheSubtotalsAndTheTotal() throws Exception {
        place(ana, line(WHOLE, 2), line(HALF, 3))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.items[0].itemName").value("Pollo a la brasa"))
                .andExpect(jsonPath("$.items[0].variantName").value("Pollo entero"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(74.90))
                .andExpect(jsonPath("$.items[0].subtotal").value(149.80))
                .andExpect(jsonPath("$.items[1].subtotal").value(127.05))
                .andExpect(jsonPath("$.totalAmount").value(276.85));
    }

    @Test
    void ignoresPricesSentByTheBrowser() throws Exception {
        place(ana, """
                {"variantId": 1, "quantity": 1, "unitPrice": 0.01, "subtotal": 0.01, "price": 0.01}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(74.90));
    }

    @Test
    void aPlacedOrderKeepsItsPricesAndNames() throws Exception {
        placedOrder(ana);
        jdbc.sql("UPDATE menu_item_variant SET price = 99.90, name = 'Otro', active = FALSE WHERE id = 1").update();
        jdbc.sql("UPDATE menu_item SET name = 'Otro'").update();

        mvc.perform(get("/api/orders").session(ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalAmount").value(74.90))
                .andExpect(jsonPath("$[0].items[0].itemName").value("Pollo a la brasa"))
                .andExpect(jsonPath("$[0].items[0].variantName").value("Pollo entero"))
                .andExpect(jsonPath("$[0].items[0].unitPrice").value(74.90));
    }

    @Test
    void datesAreInPeruTime() throws Exception {
        placedOrder(ana);
        jdbc.sql("UPDATE orders SET created_at = '2026-12-31 01:15:38+00'").update();

        mvc.perform(get("/api/orders").session(ana))
                .andExpect(jsonPath("$[0].createdAt").value("2026-12-30T20:15:38-05:00"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "UPDATE menu_item_variant SET active = FALSE WHERE id = 1",
            "UPDATE menu_item SET active = FALSE",
            "UPDATE menu_category SET active = FALSE",
            "DELETE FROM menu_item_variant WHERE id = 1"})
    void sellsNothingWhenAProductLeftTheMenu(String change) throws Exception {
        jdbc.sql(change).update();

        place(ana, line(HALF, 1), line(WHOLE, 1))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Algunos productos de tu pedido ya no están disponibles."));
        assertThat(jdbc.sql("SELECT count(*) FROM orders").query(Long.class).single()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"items\": []}", "{}", "{\"items\": [null]}",
            "{\"items\": [{\"variantId\": 1, \"quantity\": 0}]}",
            "{\"items\": [{\"variantId\": 1, \"quantity\": -2}]}",
            "{\"items\": [{\"variantId\": 1, \"quantity\": 51}]}",
            "{\"items\": [{\"variantId\": 1, \"quantity\": 1.5}]}",
            "{\"items\": [{\"variantId\": 1}]}", "{\"items\": [{\"quantity\": 1}]}", "not json"})
    void rejectsInvalidOrders(String body) throws Exception {
        send(ana, body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void listsTheOwnOrdersFromTheNewest() throws Exception {
        var first = placedOrder(ana);
        var second = placedOrder(ana);

        mvc.perform(get("/api/orders").session(ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(second, first)))
                .andExpect(jsonPath("$[0].totalAmount").value(74.90));
    }

    @Test
    void customersDoNotSeeTheOrdersOfOthers() throws Exception {
        placedOrder(ana);
        var luis = Accounts.customer(mvc, "luis@example.com");

        mvc.perform(get("/api/orders").session(luis)).andExpect(jsonPath("$", empty()));
    }

    @Test
    void orderingNeedsACustomerSession() throws Exception {
        send(new MockHttpSession(), "{\"items\": [" + line(WHOLE, 1) + "]}").andExpect(status().isUnauthorized());
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    @Test
    void theAdministratorSeesEveryOrderAndItsCustomerFromTheNewest() throws Exception {
        var luis = Accounts.customer(mvc, "luis@example.com");
        jdbc.sql("UPDATE customer SET first_name = 'Luis', last_name = 'Rojas', phone_number = NULL WHERE id = 2")
                .update();
        place(ana, line(WHOLE, 2), line(HALF, 3));
        place(luis, line(HALF, 1));

        mvc.perform(get("/api/admin/orders").session(Accounts.administrator(mvc, "admin@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].order.id", contains(2, 1)))
                .andExpect(jsonPath("$[0].customer.firstName").value("Luis"))
                .andExpect(jsonPath("$[0].customer.phoneNumber").isEmpty())
                .andExpect(jsonPath("$[0].order.totalAmount").value(42.35))
                .andExpect(jsonPath("$[1].customer.firstName").value("Ana"))
                .andExpect(jsonPath("$[1].customer.lastName").value("Quispe"))
                .andExpect(jsonPath("$[1].customer.phoneNumber").value("999 888 777"))
                .andExpect(jsonPath("$[1].order.status").value("RECEIVED"))
                .andExpect(jsonPath("$[1].order.createdAt").isNotEmpty())
                .andExpect(jsonPath("$[1].order.items[*].itemName", contains("Pollo a la brasa", "Pollo a la brasa")))
                .andExpect(jsonPath("$[1].order.items[*].variantName", contains("Pollo entero", "Medio pollo")))
                .andExpect(jsonPath("$[1].order.items[*].quantity", contains(2, 3)))
                .andExpect(jsonPath("$[1].order.totalAmount").value(276.85));
    }

    /** One for the orders with their items and one for the customers, however many there are. */
    @Test
    void theListOfTheAdministratorTakesTwoQueries() throws Exception {
        placedOrder(ana);
        placedOrder(ana);
        placedOrder(Accounts.customer(mvc, "luis@example.com"));
        var admin = Accounts.administrator(mvc, "admin@example.com");
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        mvc.perform(get("/api/admin/orders").session(admin)).andExpect(jsonPath("$", hasSize(3)));

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void theAdministratorSeesAnEmptyListBeforeTheFirstOrder() throws Exception {
        mvc.perform(get("/api/admin/orders").session(Accounts.administrator(mvc, "admin@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", empty()));
    }

    @Test
    void onlyTheAdministratorSeesTheOrdersOfEverybody() throws Exception {
        mvc.perform(get("/api/admin/orders").session(ana)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/orders")).andExpect(status().isUnauthorized());
    }

    private int placedOrder(MockHttpSession session) throws Exception {
        return JsonPath.read(place(session, line(WHOLE, 1)).andReturn().getResponse().getContentAsString(), "$.id");
    }

    private ResultActions place(MockHttpSession session, String... lines) throws Exception {
        return send(session, "{\"items\": [" + String.join(",", lines) + "]}");
    }

    private ResultActions send(MockHttpSession session, String body) throws Exception {
        return mvc.perform(post("/api/orders").with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String line(int variantId, int quantity) {
        return "{\"variantId\": %d, \"quantity\": %d}".formatted(variantId, quantity);
    }
}
