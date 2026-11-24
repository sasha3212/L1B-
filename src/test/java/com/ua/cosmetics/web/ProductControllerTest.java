package com.ua.cosmetics.web;

import com.ua.cosmetics.exception.ProductNotFoundException;
import com.ua.cosmetics.service.ProductService;
import com.ua.cosmetics.web.dto.ProductDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Тести веб-шару: лише контролер і обробник помилок, сервіс — мок. */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    private final ProductDto cream = new ProductDto(1L, "Крем", "Nivea", "Обличчя", new BigDecimal("100"), null);
    private static final String VALID = """
            {"name":"Крем","brand":"Nivea","category":"Обличчя","price":100}""";

    @Test
    void getOneReturns200() throws Exception {
        when(service.findById(1L)).thenReturn(cream);
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Крем"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.findById(9L)).thenThrow(new ProductNotFoundException(9L));
        mvc.perform(get("/api/products/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any())).thenReturn(cream);
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated());
    }

    @Test
    void createInvalidReturns400WithDetails() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(4));
    }

    @Test
    void brokenJsonReturns400() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMissingReturns404() throws Exception {
        when(service.update(eq(9L), any())).thenThrow(new ProductNotFoundException(9L));
        mvc.perform(put("/api/products/9").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongIdTypeReturns400() throws Exception {
        mvc.perform(get("/api/products/abc")).andExpect(status().isBadRequest());
    }
}
