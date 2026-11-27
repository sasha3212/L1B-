package com.ua.cosmetics.web; // пакет тестів веб-шару

import com.ua.cosmetics.TestcontainersConfig; // наш конфіг з PostgreSQL у Docker
import com.ua.cosmetics.repository.jpa.ProductJpaRepository; // Spring Data репозиторій
import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.beans.factory.annotation.Autowired; // Spring сам передає залежність
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; // додає MockMvc у повний контекст
import org.springframework.boot.test.context.SpringBootTest; // тест з повним контекстом Spring
import org.springframework.context.annotation.Import; // підключає додаткову конфігурацію
import org.springframework.http.MediaType; // типи вмісту (application/json)
import org.springframework.test.web.servlet.MockMvc; // виконує HTTP-запити в тестах без сервера

import static org.assertj.core.api.Assertions.assertThat; // перевірка значення
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // будує POST-запит
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // перевірка HTTP-статусу

/** Повний ланцюжок HTTP → сервіс → PostgreSQL: товар справді записується в базу. */
@SpringBootTest // повний контекст Spring
@AutoConfigureMockMvc // додаємо MockMvc
@Import(TestcontainersConfig.class) // справжня база в Docker
class ProductApiIntegrationTest { // інтеграційний тест

    @Autowired // Spring передає залежність
    MockMvc mvc; // виконує HTTP-запити

    @Autowired // Spring передає залежність
    ProductJpaRepository jpa; // репозиторій, щоб порахувати рядки в базі

    @Test // це тест
    void postStoresProductInDatabase() throws Exception { // POST записує товар у базу
        long before = jpa.count(); // скільки товарів було
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON) // POST нового товару
                        .content("""
                                {"name":"Помада","brand":"MAC","category":"Макіяж","price":650}""")) // кінець JSON
                .andExpect(status().isCreated()); // статус 201
        assertThat(jpa.count()).isEqualTo(before + 1); // у базі стало на 1 більше
    }
}
