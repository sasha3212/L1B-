package com.ua.cosmetics.web; // пакет веб-шару

import com.ua.cosmetics.service.ReviewService; // сервіс відгуків
import com.ua.cosmetics.web.dto.ReviewDto; // DTO відгуку для відповіді
import com.ua.cosmetics.web.dto.ReviewRequest; // DTO тіла запиту
import jakarta.validation.Valid; // запускає перевірку об'єкта
import org.springframework.http.HttpStatus; // HTTP-статуси (200, 404...)
import org.springframework.web.bind.annotation.DeleteMapping; // обробник DELETE
import org.springframework.web.bind.annotation.GetMapping; // обробник GET
import org.springframework.web.bind.annotation.PathVariable; // значення зі шляху URL
import org.springframework.web.bind.annotation.PostMapping; // обробник POST
import org.springframework.web.bind.annotation.RequestBody; // тіло запиту (JSON)
import org.springframework.web.bind.annotation.ResponseStatus; // задає HTTP-статус відповіді
import org.springframework.web.bind.annotation.RestController; // контролер, що повертає JSON

import java.util.List; // список

/**
 * Відгуки — під-ресурс товару:
 * GET    /api/products/{id}/reviews  → відгуки товару, найновіші першими
 * POST   /api/products/{id}/reviews  → додати, 201 (404, якщо товару немає)
 * DELETE /api/reviews/{reviewId}     → видалити, 204 (404, якщо відгуку немає)
 */
@RestController // контролер, відповіді перетворюються на JSON
public class ReviewController { // контролер відгуків

    private final ReviewService service; // сервіс, з яким працює контролер

    public ReviewController(ReviewService service) { // Spring передає сервіс у конструктор
        this.service = service; // запам'ятовуємо сервіс
    }

    @GetMapping("/api/products/{productId}/reviews") // GET відгуків товару
    public List<ReviewDto> list(@PathVariable Long productId) { // id товару зі шляху
        return service.findByProduct(productId); // повертаємо відгуки
    }

    @PostMapping("/api/products/{productId}/reviews") // POST нового відгуку
    @ResponseStatus(HttpStatus.CREATED) // статус 201 Created
    public ReviewDto add(@PathVariable Long productId, @Valid @RequestBody ReviewRequest request) { // id товару зі шляху, дані з тіла
        return service.add(productId, request); // додаємо відгук
    }

    @DeleteMapping("/api/reviews/{reviewId}") // DELETE відгуку
    @ResponseStatus(HttpStatus.NO_CONTENT) // статус 204 No Content
    public void delete(@PathVariable String reviewId) { // id відгуку — рядок (ObjectId)
        service.delete(reviewId); // видаляємо
    }
}
