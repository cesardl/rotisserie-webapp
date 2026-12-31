package org.sanmarcux.polleria;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.sanmarcux.polleria.Csrf.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** The modules together, only through the API: the administrator changes the menu while a customer orders. */
@IntegrationTest
class RestaurantTest {

    private static final String VARIANT = """
            {"name": "Medio pollo", "price": %s, "active": %s}""";
    private static final String ORDER = """
            {"items": [{"variantId": 1, "quantity": 2}]}""";

    @Autowired
    private MockMvc mvc;

    @Test
    void customersBuyWhatTheAdministratorOffersAtItsCurrentPrice() throws Exception {
        var admin = Accounts.administrator(mvc, "admin@example.com");
        var customer = Accounts.customer(mvc, "ana@example.com");

        send(post("/api/admin/catalog/categories"), admin, """
                {"name": "Pollos", "displayOrder": 1, "active": true}""").andExpect(status().isCreated());
        send(post("/api/admin/catalog/items"), admin, """
                {"categoryId": 1, "name": "Pollo a la brasa", "displayOrder": 1, "active": true}""")
                .andExpect(status().isCreated());
        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$", empty()));

        send(post("/api/admin/catalog/items/1/variants"), admin, VARIANT.formatted("42.90", true))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/catalog/items")).andExpect(jsonPath("$", hasSize(1)));
        send(post("/api/orders"), customer, ORDER)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(85.80));

        send(put("/api/admin/catalog/variants/1"), admin, VARIANT.formatted("45.00", true))
                .andExpect(status().isOk());
        send(post("/api/orders"), customer, ORDER).andExpect(jsonPath("$.totalAmount").value(90.00));
        mvc.perform(get("/api/orders").session(customer)).andExpect(jsonPath("$[1].totalAmount").value(85.80));

        send(put("/api/admin/catalog/variants/1"), admin, VARIANT.formatted("45.00", false))
                .andExpect(status().isOk());
        send(post("/api/orders"), customer, ORDER).andExpect(status().isConflict());
        mvc.perform(get("/api/orders").session(customer)).andExpect(jsonPath("$", hasSize(2)));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, MockHttpSession session, String body)
            throws Exception {
        return mvc.perform(request.with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
