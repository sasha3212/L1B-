package com.ua.cosmetics.web; // пакет тестів веб-шару

import com.ua.cosmetics.MongoContainerConfig; // MongoDB у Docker
import com.ua.cosmetics.TestcontainersConfig; // PostgreSQL у Docker
import com.ua.cosmetics.domain.Review; // документ відгуку
import com.ua.cosmetics.repository.mongo.ReviewRepository; // відгуки в MongoDB
import org.junit.jupiter.api.BeforeEach; // метод, що виконується перед кожним тестом
import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.beans.factory.annotation.Autowired; // Spring сам передає залежність
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; // додає MockMvc у повний контекст
import org.springframework.boot.test.context.SpringBootTest; // тест з повним контекстом Spring
import org.springframework.context.annotation.Import; // підключає додаткову конфігурацію
import org.springframework.http.MediaType; // типи вмісту (application/json)
import org.springframework.test.web.servlet.MockMvc; // виконує HTTP-запити в тестах без сервера

import java.time.Instant; // момент часу

import static org.assertj.core.api.Assertions.assertThat; // перевірка значення
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete; // будує DELETE-запит
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get; // будує GET-запит
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // будує POST-запит
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath; // перевірка поля в JSON
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // перевірка HTTP-статусу

/**
 * Відгуки на справжніх базах: товари в PostgreSQL, відгуки в MongoDB (обидві в Docker).
 * Перед кожним тестом колекція reviews очищається, кожен тест сам готує свої дані.
 */
@SpringBootTest // повний контекст Spring
@AutoConfigureMockMvc // додаємо MockMvc
@Import({TestcontainersConfig.class, MongoContainerConfig.class}) // PostgreSQL + MongoDB у Docker
class ReviewApiIntegrationTest { // інтеграційний тест відгуків

    @Autowired // Spring передає залежність
    MockMvc mvc; // виконує HTTP-запити

    @Autowired // Spring передає залежність
    ReviewRepository reviews; // репозиторій, щоб підготувати й перевірити дані в MongoDB

    @BeforeEach // перед кожним тестом
    void clean() { // очищення
        reviews.deleteAll(); // порожня колекція reviews
    }

    @Test // це тест
    void postSavesReviewInMongo() throws Exception { // POST зберігає відгук у MongoDB
        mvc.perform(post("/api/products/1/reviews").contentType(MediaType.APPLICATION_JSON) // відгук на товар 1
                        .content("{\"author\":\"Оля\",\"rating\":5,\"text\":\"Супер крем\"}")) // тіло запиту
                .andExpect(status().isCreated()) // статус 201
                .andExpect(jsonPath("$.id").isNotEmpty()); // MongoDB видала id
        assertThat(reviews.findByProductIdOrderByCreatedAtDesc(1L)).hasSize(1); // у MongoDB один відгук
    }

    @Test // це тест
    void listReturnsNewestFirst() throws Exception { // GET повертає найновіші першими
        reviews.save(new Review(null, 2L, "Іра", 3, "старий", Instant.parse("2026-01-01T10:00:00Z"))); // старіший відгук
        reviews.save(new Review(null, 2L, "Оля", 5, "новий", Instant.parse("2026-02-01T10:00:00Z"))); // новіший відгук
        mvc.perform(get("/api/products/2/reviews")) // GET відгуків товару 2
                .andExpect(status().isOk()) // статус 200
                .andExpect(jsonPath("$.length()").value(2)) // два відгуки
                .andExpect(jsonPath("$[0].text").value("новий")); // першим іде новіший
    }

    @Test // це тест
    void reviewForMissingProductReturns404() throws Exception { // відгук на неіснуючий товар
        mvc.perform(post("/api/products/999/reviews").contentType(MediaType.APPLICATION_JSON) // товару 999 немає в PostgreSQL
                        .content("{\"author\":\"Оля\",\"rating\":5,\"text\":\"Супер\"}")) // коректне тіло
                .andExpect(status().isNotFound()); // статус 404
        assertThat(reviews.count()).isZero(); // нічого не збережено
    }

    @Test // це тест
    void invalidReviewReturns400() throws Exception { // некоректний відгук
        mvc.perform(post("/api/products/1/reviews").contentType(MediaType.APPLICATION_JSON) // відгук на товар 1
                        .content("{\"author\":\"\",\"rating\":7,\"text\":\"\"}")) // порожні поля й оцінка 7
                .andExpect(status().isBadRequest()) // статус 400
                .andExpect(jsonPath("$.details.length()").value(3)); // три помилки: автор, оцінка, текст
    }

    @Test // це тест
    void deleteRemovesReview() throws Exception { // видалення відгуку
        Review saved = reviews.save(new Review(null, 1L, "Оля", 4, "норм", Instant.now())); // готуємо відгук
        mvc.perform(delete("/api/reviews/" + saved.getId())) // DELETE за id
                .andExpect(status().isNoContent()); // статус 204
        assertThat(reviews.existsById(saved.getId())).isFalse(); // відгуку більше немає
        mvc.perform(delete("/api/reviews/" + saved.getId())) // повторне видалення
                .andExpect(status().isNotFound()); // статус 404
    }
}
