package com.ua.cosmetics.web;

import com.ua.cosmetics.TestcontainersConfig;
import com.ua.cosmetics.repository.jpa.ProductJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Повний ланцюжок HTTP → сервіс → PostgreSQL: товар справді записується в базу. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class ProductApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductJpaRepository jpa;

    @Test
    void postStoresProductInDatabase() throws Exception {
        long before = jpa.count();
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Помада","brand":"MAC","category":"Макіяж","price":650}"""))
                .andExpect(status().isCreated());
        assertThat(jpa.count()).isEqualTo(before + 1);
    }
}
