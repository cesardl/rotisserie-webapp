package org.sanmarcux.polleria.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sanmarcux.polleria.Accounts.PASSWORD;
import static org.sanmarcux.polleria.Accounts.register;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class CustomerRegistrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private JsonMapper json;

    /** The comparison is strict: nothing else, such as the password, may appear in the profile. */
    @Test
    void createsTheAccountAndTheProfile() throws Exception {
        var session = Accounts.customer(mvc, "Ana@Example.com");

        mvc.perform(get("/api/customers/me").session(session))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id": 1, "firstName": "Ana", "lastName": "Quispe", "phoneNumber": "999 888 777",
                         "email": "ana@example.com"}""", JsonCompareMode.STRICT));
        assertThat(jdbc.sql("SELECT email FROM app_user").query(String.class).single())
                .isEqualTo("ana@example.com");
    }

    @Test
    void customersOnlySeeTheirOwnProfile() throws Exception {
        var ana = Accounts.customer(mvc, "ana@example.com");
        var luis = Accounts.customer(mvc, "luis@example.com");
        var admin = Accounts.administrator(mvc, "admin@example.com");

        mvc.perform(get("/api/customers/me").session(ana)).andExpect(jsonPath("$.email").value("ana@example.com"));
        mvc.perform(get("/api/customers/me").session(luis)).andExpect(jsonPath("$.email").value("luis@example.com"));
        mvc.perform(get("/api/customers/me").session(admin)).andExpect(status().isForbidden());
        mvc.perform(get("/api/customers/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void hashesThePasswordAndNeverLogsIt(CapturedOutput output) throws Exception {
        register(mvc, "ana@example.com").andExpect(status().isCreated());

        assertThat(jdbc.sql("SELECT password_hash FROM app_user").query(String.class).single())
                .startsWith("{bcrypt}");
        assertThat(output.getAll()).doesNotContain(PASSWORD);
    }

    @Test
    void anEmailHasOneAccountInAnyCase() throws Exception {
        register(mvc, "ana@example.com").andExpect(status().isCreated());

        register(mvc, "ANA@example.com")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe una cuenta con ese correo."));
    }

    @Test
    void simultaneousRegistrationsOfAnEmailCreateOneAccount() throws Exception {
        try (var executor = Executors.newFixedThreadPool(6)) {
            var registrations = IntStream.range(0, 6).<Callable<Integer>>mapToObj(i -> () ->
                    register(mvc, "ana@example.com").andReturn().getResponse().getStatus()).toList();
            var statuses = executor.invokeAll(registrations).stream().map(result -> result.resultNow()).toList();

            assertThat(statuses).containsOnly(201, 409).containsOnlyOnce(201);
        }
        assertThat(jdbc.sql("SELECT count(*) FROM customer").query(Long.class).single()).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource({
            "firstName, ' '", "firstName,", "lastName,", "email,", "email, anaexample.com",
            "phoneNumber, llámame", "phoneNumber, 12345",
            "password,", "password, 1234567", "password, '         '",
            // 37 letters of 2 bytes: more than bcrypt accepts
            "password, ñññññññññññññññññññññññññññññññññññññ"})
    void rejectsInvalidFieldsByName(String field, String value) throws Exception {
        registerWith(field, value)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).isNotEmpty());
    }

    @Test
    void thePhoneNumberIsOptional() throws Exception {
        registerWith("phoneNumber", null).andExpect(status().isCreated());
    }

    /** The role is not part of a registration, so asking for one changes nothing. */
    @Test
    void nobodyRegistersAsAdministrator() throws Exception {
        registerWith("role", "ADMIN");

        assertThat(jdbc.sql("SELECT r.name FROM app_user u JOIN role r ON r.id = u.role_id")
                .query(String.class).list()).doesNotContain("ADMIN");
    }

    private ResultActions registerWith(String field, String value) throws Exception {
        var registration = new HashMap<String, Object>(Map.of("firstName", "Ana", "lastName", "Quispe",
                "phoneNumber", "999888777", "email", "ana@example.com", "password", PASSWORD));
        registration.put(field, value);
        return mvc.perform(post("/api/customers").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(registration)));
    }
}
