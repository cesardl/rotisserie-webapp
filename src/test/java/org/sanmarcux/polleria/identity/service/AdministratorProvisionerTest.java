package org.sanmarcux.polleria.identity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.sanmarcux.polleria.Accounts.logIn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class AdministratorProvisionerTest {

    private static final String EMAIL = "admin@example.com";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AccountService accounts;

    @Test
    void createsAnAdministratorWhoCanLogIn(CapturedOutput output) throws Exception {
        start(EMAIL, "primera-clave");

        var session = logIn(mvc, EMAIL, "primera-clave")
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/auth/session").session((MockHttpSession) session))
                .andExpect(jsonPath("$.role").value("ADMIN"));
        assertThat(output.getAll()).doesNotContain("primera-clave");
    }

    @Test
    void laterStartsChangeNothing() throws Exception {
        start(EMAIL, "primera-clave");

        start(EMAIL, "segunda-clave");
        start("otro@example.com", "segunda-clave");

        logIn(mvc, EMAIL, "primera-clave").andExpect(status().isNoContent());
        logIn(mvc, "otro@example.com", "segunda-clave").andExpect(status().isUnauthorized());
    }

    @Test
    void startsWithoutAnAdministratorWhenNotConfigured(CapturedOutput output) {
        start("", "");

        assertThat(accounts.administratorExists()).isFalse();
        assertThat(output.getAll()).contains("There is no administrator");
    }

    @Test
    void refusesAShortPassword() {
        assertThatIllegalStateException().isThrownBy(() -> start(EMAIL, "corta"))
                .withMessageNotContaining("corta");
        assertThat(accounts.administratorExists()).isFalse();
    }

    private void start(String email, String password) {
        new AdministratorProvisioner(accounts, email, password).run(null);
    }
}
