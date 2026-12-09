package com.ua.cosmetics.service; // пакет сервісів

import com.ua.cosmetics.domain.Review; // документ відгуку
import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.exception.ReviewNotFoundException; // виняток «відгук не знайдено»
import com.ua.cosmetics.repository.ProductRepository; // товари в PostgreSQL
import com.ua.cosmetics.repository.mongo.ReviewRepository; // відгуки в MongoDB
import com.ua.cosmetics.web.dto.ReviewDto; // DTO відгуку для відповіді
import com.ua.cosmetics.web.dto.ReviewRequest; // DTO тіла запиту
import org.springframework.stereotype.Service; // бін шару логіки

import java.time.Instant; // момент часу
import java.time.temporal.ChronoUnit; // одиниці часу (мілісекунди)
import java.util.List; // список

/**
 * Відгуки працюють з двома базами: товар шукаємо в PostgreSQL, відгук пишемо в MongoDB.
 * Зовнішнього ключа між базами немає, тому існування товару перевіряє сам сервіс.
 * @Transactional тут не допоможе: транзакція PostgreSQL не охоплює MongoDB.
 */
@Service // бін шару логіки
public class ReviewService { // сервіс відгуків

    private final ReviewRepository reviews; // сховище відгуків (MongoDB)
    private final ProductRepository products; // сховище товарів (PostgreSQL)

    public ReviewService(ReviewRepository reviews, ProductRepository products) { // Spring передає обидва репозиторії
        this.reviews = reviews; // запам'ятовуємо репозиторій відгуків
        this.products = products; // запам'ятовуємо репозиторій товарів
    }

    public List<ReviewDto> findByProduct(Long productId) { // відгуки одного товару
        checkProductExists(productId); // немає товару → 404
        return reviews.findByProductIdOrderByCreatedAtDesc(productId).stream() // найновіші першими
                .map(ReviewDto::from) // перетворюємо на DTO
                .toList(); // збираємо в список
    }

    public ReviewDto add(Long productId, ReviewRequest request) { // додати відгук
        checkProductExists(productId); // перевірка узгодженості: товар має бути в PostgreSQL
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS); // Mongo зберігає час з точністю до мілісекунд
        Review review = new Review(null, productId, request.author(), request.rating(), request.text(), now); // id = null, його видасть MongoDB
        return ReviewDto.from(reviews.save(review)); // зберігаємо в MongoDB і повертаємо DTO
    }

    public void delete(String reviewId) { // видалити відгук
        if (!reviews.existsById(reviewId)) { // якщо такого відгуку немає
            throw new ReviewNotFoundException(reviewId); // то 404
        }
        reviews.deleteById(reviewId); // видаляємо з MongoDB
    }

    private void checkProductExists(Long productId) { // перевірка, що товар існує
        if (products.findById(productId).isEmpty()) { // товару в PostgreSQL немає
            throw new ProductNotFoundException(productId); // → 404
        }
    }
}
