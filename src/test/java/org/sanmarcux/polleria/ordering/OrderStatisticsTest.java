package org.sanmarcux.polleria.ordering;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class OrderStatisticsTest {

    private static final ZoneId PERU = ZoneId.of("America/Lima");
    private static final LocalTime NOON = LocalTime.NOON;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    private final LocalDate today = LocalDate.now(PERU);
    private MockHttpSession admin;

    @BeforeEach
    void insertAMenuAndTheAccounts() throws Exception {
        admin = Accounts.administrator(mvc, "admin@example.com");
        jdbc.sql("INSERT INTO menu_category (id, name, display_order, active) VALUES (1, 'Todo', 1, TRUE)").update();
        jdbc.sql("""
                INSERT INTO menu_item (id, category_id, name, display_order, active)
                VALUES (1, 1, 'Pollo a la brasa', 1, TRUE)""").update();
        jdbc.sql("""
                INSERT INTO menu_item_variant (id, menu_item_id, name, price, active)
                VALUES (1, 1, 'Pollo entero', 10, TRUE)""").update();
    }

    @Test
    void addsUpTheOrdersByStatusAndOnlyThePaidOnesAreConfirmed() throws Exception {
        order("PAID", "30.50", today, NOON);
        order("REJECTED", "5.00", today, NOON);
        order("RECEIVED", "10.00", today, NOON);
        order("DELIVERED", "7.20", today, NOON);
        order("RECEIVED", "20.00", today, NOON);

        statistics()
                .andExpect(jsonPath("$.statuses[*].status", contains("RECEIVED", "DELIVERED", "PAID", "REJECTED")))
                .andExpect(jsonPath("$.statuses[*].orders", contains(2, 1, 1, 1)))
                .andExpect(jsonPath("$.statuses[0].amount").value(30.00))
                .andExpect(jsonPath("$.totalAmount").value(72.70))
                .andExpect(jsonPath("$.confirmedAmount").value(30.50))
                .andExpect(jsonPath("$.days[29].orders").value(5))
                .andExpect(jsonPath("$.days[29].amount").value(72.70));
    }

    /** At 23:30 in Lima it is already 4:30 of the next day in UTC. */
    @Test
    void anOrderCountsOnItsDayAndHourInPeru() throws Exception {
        order("RECEIVED", "10.00", today.minusDays(1), LocalTime.of(23, 30));

        statistics()
                .andExpect(jsonPath("$.days[28].date").value(today.minusDays(1).toString()))
                .andExpect(jsonPath("$.days[28].orders").value(1))
                .andExpect(jsonPath("$.days[28].amount").value(10.00))
                .andExpect(jsonPath("$.days[29].orders").value(0))
                .andExpect(jsonPath("$.ordersByHour[23]").value(1))
                .andExpect(jsonPath("$.ordersByHour[4]").value(0));
    }

    @Test
    void theDaysHoursAndProductsAreThoseOfTheLast30Days() throws Exception {
        item(order("PAID", "10.00", today.minusDays(29), LocalTime.MIDNIGHT), "Dentro", 1);
        item(order("PAID", "20.00", today.minusDays(30), LocalTime.of(23, 59)), "Fuera", 9);

        statistics()
                .andExpect(jsonPath("$.days", hasSize(30)))
                .andExpect(jsonPath("$.days[0].date").value(today.minusDays(29).toString()))
                .andExpect(jsonPath("$.days[0].orders").value(1))
                .andExpect(jsonPath("$.days[29].date").value(today.toString()))
                .andExpect(jsonPath("$.ordersByHour[0]").value(1))
                .andExpect(jsonPath("$.ordersByHour[23]").value(0))
                .andExpect(jsonPath("$.products[*].name", contains("Dentro")))
                .andExpect(jsonPath("$.totalAmount").value(30.00));
    }

    @Test
    void listsTheFiveProductsWithTheMostUnitsAndThenByName() throws Exception {
        var first = order("RECEIVED", "10.00", today, NOON);
        var second = order("REJECTED", "10.00", today, NOON);
        item(first, "Papas fritas", 2);
        item(first, "Chicha morada", 3);
        item(second, "Chicha morada", 4);
        item(second, "Anticuchos", 2);
        item(second, "Mollejitas", 5);
        item(second, "Inka Kola", 1);
        item(second, "Ensalada", 1);

        statistics()
                .andExpect(jsonPath("$.products[*].name",
                        contains("Chicha morada", "Mollejitas", "Anticuchos", "Papas fritas", "Ensalada")))
                .andExpect(jsonPath("$.products[*].units", contains(7, 5, 2, 2, 1)));
    }

    @Test
    void withoutOrdersEverythingIsZero() throws Exception {
        statistics()
                .andExpect(jsonPath("$.statuses", empty()))
                .andExpect(jsonPath("$.totalAmount").value(0))
                .andExpect(jsonPath("$.confirmedAmount").value(0))
                .andExpect(jsonPath("$.days", hasSize(30)))
                .andExpect(jsonPath("$.days[*].orders", everyItem(is(0))))
                .andExpect(jsonPath("$.ordersByHour", hasSize(24)))
                .andExpect(jsonPath("$.ordersByHour", everyItem(is(0))))
                .andExpect(jsonPath("$.products", empty()));
    }

    @Test
    void onlyTheAdministratorSeesThem() throws Exception {
        mvc.perform(get("/api/admin/orders/statistics").session(Accounts.customer(mvc, "ana@example.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/orders/statistics")).andExpect(status().isUnauthorized());
    }

    private ResultActions statistics() throws Exception {
        return mvc.perform(get("/api/admin/orders/statistics").session(admin)).andExpect(status().isOk());
    }

    /** At a time in Peru. The account of the administrator was a customer before, so it can have orders here. */
    private long order(String status, String amount, LocalDate date, LocalTime time) {
        return jdbc.sql("""
                INSERT INTO orders (customer_id, status, total_amount, created_at, updated_at)
                VALUES (1, ?, ?, ?, now()) RETURNING id""")
                .param(status).param(new BigDecimal(amount)).param(date.atTime(time).atZone(PERU).toOffsetDateTime())
                .query(Long.class).single();
    }

    private void item(long order, String name, int quantity) {
        jdbc.sql("""
                INSERT INTO order_item
                    (order_id, menu_item_variant_id, item_name, variant_name, quantity, unit_price, subtotal)
                VALUES (?, 1, ?, 'Única', ?, 1, ?)""")
                .param(order).param(name).param(quantity).param(quantity).update();
    }
}
