package com.ua.cosmetics.web; // пакет тестів веб-шару

import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.service.ProductService; // сервіс товарів
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.beans.factory.annotation.Autowired; // Spring сам передає залежність
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest; // тест лише веб-шару
import org.springframework.http.MediaType; // типи вмісту (application/json)
import org.springframework.test.context.bean.override.mockito.MockitoBean; // мок замість біна в контексті
import org.springframework.test.web.servlet.MockMvc; // виконує HTTP-запити в тестах без сервера

import java.math.BigDecimal; // точне десяткове число для грошей

import static org.mockito.ArgumentMatchers.any; // будь-який аргумент
import static org.mockito.ArgumentMatchers.eq; // аргумент дорівнює значенню
import static org.mockito.Mockito.when; // налаштування відповіді мока
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get; // будує GET-запит
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // будує POST-запит
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put; // будує PUT-запит
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath; // перевірка поля в JSON
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // перевірка HTTP-статусу

/** Тести веб-шару: лише контролер і обробник помилок, сервіс — мок. */
@WebMvcTest(ProductController.class) // піднімаємо лише контролер товарів
class ProductControllerTest { // клас тестів контролера

    @Autowired // Spring передає залежність
    MockMvc mvc; // виконує запити без справжнього сервера

    @MockitoBean // мок сервісу в контексті Spring
    ProductService service; // фальшивий сервіс

    private final ProductDto cream = new ProductDto(1L, "Крем", "Nivea", "Обличчя", new BigDecimal("100"), null); // тестовий товар
    private static final String VALID = """
            {"name":"Крем","brand":"Nivea","category":"Обличчя","price":100}"""; // кінець JSON коректного товару

    @Test // це тест
    void getOneReturns200() throws Exception { // GET існуючого товару → 200
        when(service.findById(1L)).thenReturn(cream); // мок повертає товар
        mvc.perform(get("/api/products/1")) // GET /api/products/1
                .andExpect(status().isOk()) // статус 200
                .andExpect(jsonPath("$.name").value("Крем")); // у JSON поле name = «Крем»
    }

    @Test // це тест
    void getMissingReturns404() throws Exception { // GET неіснуючого → 404
        when(service.findById(9L)).thenThrow(new ProductNotFoundException(9L)); // мок кидає виняток
        mvc.perform(get("/api/products/9")) // GET /api/products/9
                .andExpect(status().isNotFound()) // статус 404
                .andExpect(jsonPath("$.status").value(404)); // у тілі помилки status = 404
    }

    @Test // це тест
    void createReturns201() throws Exception { // POST коректного товару → 201
        when(service.create(any())).thenReturn(cream); // мок створює товар
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(VALID)) // POST з коректним JSON
                .andExpect(status().isCreated()); // статус 201
    }

    @Test // це тест
    void createInvalidReturns400WithDetails() throws Exception { // POST некоректного → 400
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON) // POST з порожньою назвою і від'ємною ціною
                        .content("{\"name\":\"\",\"price\":-1}")) // тіло запиту
                .andExpect(status().isBadRequest()) // статус 400
                .andExpect(jsonPath("$.details.length()").value(4)); // чотири помилки: назва, бренд, категорія, ціна
    }

    @Test // це тест
    void brokenJsonReturns400() throws Exception { // зламаний JSON → 400
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{oops")) // POST з неправильним JSON
                .andExpect(status().isBadRequest()); // статус 400
    }

    @Test // це тест
    void updateMissingReturns404() throws Exception { // PUT неіснуючого → 404
        when(service.update(eq(9L), any())).thenThrow(new ProductNotFoundException(9L)); // мок кидає виняток для id 9
        mvc.perform(put("/api/products/9").contentType(MediaType.APPLICATION_JSON).content(VALID)) // PUT /api/products/9
                .andExpect(status().isNotFound()); // статус 404
    }

    @Test // це тест
    void wrongIdTypeReturns400() throws Exception { // id не число → 400
        mvc.perform(get("/api/products/abc")).andExpect(status().isBadRequest()); // GET /api/products/abc → 400
    }
}
