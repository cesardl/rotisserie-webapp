package org.sanmarcux.polleria;

import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.support.WebApplicationContextUtils;

/** Accounts for tests, created and used through the API. */
public final class Accounts {

    public static final String PASSWORD = "Secreto-de-prueba";

    private Accounts() {
    }

    public static ResultActions register(MockMvc mvc, String email) throws Exception {
        return mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                {"firstName": "Ana", "lastName": "Quispe", "phoneNumber": "999 888 777",
                 "email": "%s", "password": "%s"}""".formatted(email, PASSWORD)));
    }

    public static ResultActions logIn(MockMvc mvc, String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").with(csrf())
                .param("username", email).param("password", password));
    }

    /** Returns the session of a new customer. */
    public static MockHttpSession customer(MockMvc mvc, String email) throws Exception {
        register(mvc, email).andExpect(status().isCreated());
        return session(mvc, email);
    }

    /** Returns the session of a new administrator. The role is set in the database: the API cannot do it. */
    public static MockHttpSession administrator(MockMvc mvc, String email) throws Exception {
        register(mvc, email).andExpect(status().isCreated());
        WebApplicationContextUtils.getRequiredWebApplicationContext(mvc.getDispatcherServlet().getServletContext())
                .getBean(JdbcClient.class)
                .sql("UPDATE app_user SET role_id = (SELECT id FROM role WHERE name = 'ADMIN') WHERE email = ?")
                .param(email).update();
        return session(mvc, email);
    }

    /** Returns the session of an account that uses the test password. */
    public static MockHttpSession session(MockMvc mvc, String email) throws Exception {
        return (MockHttpSession) logIn(mvc, email, PASSWORD)
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }
}
