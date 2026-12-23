package com.bussineshub.erp;

import com.bussineshub.erp.dto.RegisterRequest;
import com.bussineshub.erp.model.User;
import com.bussineshub.erp.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:erp;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.password=",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "jwt.secret=only-for-local-tests-not-a-deployment-key"
})
@AutoConfigureMockMvc
class WebFlowTest {
    @Autowired MockMvc mvc;
    @Autowired AuthService auth;
    @Autowired ObjectMapper mapper;

    private String bearer;

    private long create(String path, String json) throws Exception {
        String body = mvc.perform(post(path).header("Authorization", bearer)
                        .contentType("application/json").content(json))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }

    @Test
    void invoiceAndStock() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(post("/auth/register")).andExpect(status().is4xxClientError());
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("test-only-password");
        request.setRole(User.Role.ADMIN);
        bearer = "Bearer " + auth.register(request).getToken();
        long client = create("/customers", """
                {"name":"Estudio","documentNumber":"12345678Z","email":"a@example.com"}
                """);
        long product = create("/products", """
                {"name":"Mesa","code":"A1","price":350,"stock":18}
                """);
        long invoice = create("/invoices", """
                {"customerId":%d,"issueDate":"2026-12-01","items":[{"productId":%d,"quantity":1}]}
                """.formatted(client, product));
        stock(product, 17);
        for (int i = 0; i < 2; i++) {
            mvc.perform(patch("/invoices/" + invoice + "/cancel").header("Authorization", bearer))
                    .andExpect(status().isOk());
        }
        stock(product, 18);
    }

    private void stock(long id, int expected) throws Exception {
        mvc.perform(get("/products/" + id).header("Authorization", bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(expected));
    }
}
