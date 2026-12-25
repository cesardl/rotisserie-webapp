package org.sanmarcux.polleria.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sanmarcux.polleria.Accounts.PASSWORD;
import static org.sanmarcux.polleria.Accounts.logIn;
import static org.sanmarcux.polleria.Accounts.register;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class SessionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;

    @Test
    void anonymousVisitorsHaveNoRoleAndOpenNoSession() throws Exception {
        var request = mvc.perform(get("/api/auth/session"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"role\": null, \"email\": null}", JsonCompareMode.STRICT))
                .andReturn().getRequest();

        assertThat(request.getSession(false)).isNull();
    }

    @Test
    void aCustomerIsSignedInUntilTheyLogOut() throws Exception {
        var session = Accounts.customer(mvc, "ana@example.com");
        mvc.perform(get("/api/auth/session").session(session))
                .andExpect(content().json("{\"role\": \"CUSTOMER\", \"email\": \"ana@example.com\"}"));

        mvc.perform(post("/api/auth/logout").with(csrf()).session(session)).andExpect(status().isNoContent());

        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void theEmailIsAcceptedInAnyCase() throws Exception {
        register(mvc, "ana@example.com");

        logIn(mvc, " ANA@Example.com ", PASSWORD).andExpect(status().isNoContent());
    }

    /** The legacy login only compared the password. */
    @ParameterizedTest
    @CsvSource({"otra@example.com, " + PASSWORD, "ana@example.com, otra-clave", "ana@example.com, ''"})
    void wrongCredentialsGetTheSameAnswer(String email, String password) throws Exception {
        register(mvc, "ana@example.com");

        logIn(mvc, email, password)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Correo o contraseña incorrectos."));
    }

    @Test
    void disabledAccountsCannotLogIn() throws Exception {
        register(mvc, "ana@example.com");
        jdbc.sql("UPDATE app_user SET enabled = FALSE").update();

        logIn(mvc, "ana@example.com", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void customersCannotReachTheAdministration() throws Exception {
        var customer = Accounts.customer(mvc, "ana@example.com");

        mvc.perform(get("/api/admin/anything").session(customer))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tienes permiso para esta operación."));
        mvc.perform(get("/api/admin/anything")).andExpect(status().isUnauthorized());
    }
}
