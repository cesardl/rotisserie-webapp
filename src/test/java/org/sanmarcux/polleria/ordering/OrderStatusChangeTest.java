package org.sanmarcux.polleria.ordering;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Every test starts with order 1, from Ana, just received. */
@IntegrationTest
class OrderStatusChangeTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private PlatformTransactionManager transactions;

    private MockHttpSession ana;
    private MockHttpSession admin;

    @BeforeEach
    void insertAnOrder() throws Exception {
        ana = Accounts.customer(mvc, "ana@example.com");
        admin = Accounts.administrator(mvc, "admin@example.com");
        jdbc.sql("""
                INSERT INTO orders (customer_id, status, total_amount, created_at, updated_at)
                VALUES (1, 'RECEIVED', 74.90, now(), now())""").update();
    }

    @Test
    void theAdministratorTakesAnOrderUntilItIsPaidAndTheCustomerSeesIt() throws Exception {
        for (var next : List.of("PROCESSING", "DELIVERED", "PAID")) {
            change(admin, next).andExpect(status().isOk()).andExpect(jsonPath("$.status").value(next));
            mvc.perform(get("/api/orders").session(ana)).andExpect(jsonPath("$[0].status").value(next));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"RECEIVED", "PROCESSING", "DELIVERED"})
    void customersAndTheAdministratorCanRejectAnOrderUntilItIsPaid(String current) throws Exception {
        setStatus(current);
        reject(ana).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));

        setStatus(current);
        change(admin, "REJECTED").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @ParameterizedTest
    @CsvSource({"RECEIVED, PAID", "PROCESSING, PROCESSING", "DELIVERED, PROCESSING", "PAID, REJECTED",
            "REJECTED, RECEIVED"})
    void refusesAnyOtherChange(String current, String next) throws Exception {
        setStatus(current);

        change(admin, next)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Este pedido no puede pasar a ese estado. Actualiza la página para ver el actual."));
        assertThat(currentStatus()).isEqualTo(current);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PAID", "REJECTED"})
    void customersCannotRejectAFinishedOrder(String current) throws Exception {
        setStatus(current);

        reject(ana).andExpect(status().isConflict());
        assertThat(currentStatus()).isEqualTo(current);
    }

    @Test
    void customersCannotRejectTheOrderOfAnother() throws Exception {
        reject(Accounts.customer(mvc, "luis@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ese pedido no existe."));
        assertThat(currentStatus()).isEqualTo("RECEIVED");
    }

    @Test
    void anUnknownOrderIsNotFound() throws Exception {
        jdbc.sql("DELETE FROM orders").update();

        change(admin, "PROCESSING").andExpect(status().isNotFound());
        reject(ana).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"status\": null}", "{\"status\": \"COOKING\"}", "{\"status\": 1}", "not json"})
    void rejectsUnknownStatuses(String body) throws Exception {
        send(admin, body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        assertThat(currentStatus()).isEqualTo("RECEIVED");
    }

    @Test
    void eachRoleHasItsOwnWay() throws Exception {
        change(ana, "PAID").andExpect(status().isForbidden());
        reject(admin).andExpect(status().isForbidden());
        change(new MockHttpSession(), "PAID").andExpect(status().isUnauthorized());
        reject(new MockHttpSession()).andExpect(status().isUnauthorized());
        assertThat(currentStatus()).isEqualTo("RECEIVED");
    }

    /** Without the lock, the administrator would still read "received" and bring the rejected order back. */
    @Test
    void ofTwoChangesAtOnceTheSecondSeesTheFirst() throws Exception {
        try (var secondPerson = Executors.newSingleThreadExecutor()) {
            var answer = new TransactionTemplate(transactions).execute(firstChange -> {
                setStatus("REJECTED");
                var second = secondPerson.submit(() ->
                        change(admin, "PROCESSING").andReturn().getResponse().getStatus());
                await().until(() -> jdbc.sql("SELECT count(*) FROM pg_locks WHERE NOT granted")
                        .query(Long.class).single() > 0);
                return second;
            });

            assertThat(answer.get(10, SECONDS)).isEqualTo(409);
        }
        assertThat(currentStatus()).isEqualTo("REJECTED");
    }

    private ResultActions change(MockHttpSession session, String status) throws Exception {
        return send(session, "{\"status\": \"%s\"}".formatted(status));
    }

    private ResultActions send(MockHttpSession session, String body) throws Exception {
        return mvc.perform(put("/api/admin/orders/1/status").with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions reject(MockHttpSession session) throws Exception {
        return mvc.perform(post("/api/orders/1/rejection").with(csrf()).session(session));
    }

    private void setStatus(String status) {
        jdbc.sql("UPDATE orders SET status = ?").param(status).update();
    }

    private String currentStatus() {
        return jdbc.sql("SELECT status FROM orders").query(String.class).single();
    }
}
