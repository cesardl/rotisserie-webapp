package org.sanmarcux.polleria.config;

import static org.hamcrest.Matchers.containsString;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class WebFoundationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void unlistedPathsNeedASession() throws Exception {
        mvc.perform(get("/api/anything"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Inicia sesión para continuar."));
    }

    @Test
    void writesWithoutACsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/api/anything"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(post("/api/anything").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void theApiDocumentationIsPublic() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Pollería API"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    void pagesOnlyRunTheirOwnScripts() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
    }
}
