package com.ua.cosmetics.service; // пакет сервісів

import com.ua.cosmetics.domain.Product; // сутність товару
import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.repository.ProductRepository; // інтерфейс сховища товарів
import com.ua.cosmetics.repository.mongo.ReviewRepository; // відгуки в MongoDB
import com.ua.cosmetics.web.dto.PageDto; // DTO однієї сторінки
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import com.ua.cosmetics.web.dto.ProductRequest; // DTO тіла запиту POST/PUT
import org.springframework.data.domain.PageRequest; // запит на конкретну сторінку
import org.springframework.data.domain.Pageable; // параметри сторінки: номер, розмір, сортування
import org.springframework.stereotype.Service; // бін шару логіки
import org.springframework.transaction.annotation.Transactional; // транзакції

import java.util.List; // список

/** Бізнес-логіка товарів. */
@Service // бін шару логіки
@Transactional // кожен метод виконується в транзакції
public class ProductService { // сервіс товарів

    private final ProductRepository repository; // репозиторій, з яким працює сервіс
    private final ReviewRepository reviews; // відгуки в MongoDB, щоб прибрати їх разом з товаром

    public ProductService(ProductRepository repository, ReviewRepository reviews) { // Spring передає обидва репозиторії
        this.repository = repository; // запам'ятовуємо репозиторій
        this.reviews = reviews; // запам'ятовуємо репозиторій відгуків
    }

    public List<ProductDto> findAll(String category) { // список з необов'язковим фільтром за категорією
        List<Product> products = (category == null || category.isBlank()) // якщо категорії немає
                ? repository.findAll() // то всі товари
                : repository.findByCategory(category); // інакше лише цієї категорії
        return products.stream().map(ProductDto::from).toList(); // перетворюємо на DTO
    }

    public PageDto<ProductDto> findPage(String category, Pageable pageable) { // сторінка товарів
        return PageDto.from(repository.findPage(category, pageable).map(ProductDto::from)); // беремо сторінку і перетворюємо кожен товар на DTO
    }

    public PageDto<ProductDto> findCheap(int page, int size) { // сторінка дешевих товарів
        return PageDto.from(repository.findCheap(PageRequest.of(page, size)).map(ProductDto::from)); // PageRequest.of(page, size) — номер і розмір сторінки
    }

    public long countByBrand(String brand) { // кількість товарів бренду
        return repository.countByBrand(brand); // викликаємо функцію БД через репозиторій
    }

    public List<ProductDto> search(String query) { // повнотекстовий пошук
        if (query == null || query.isBlank()) { // порожній запит
            return List.of(); // нічого не шукаємо
        }
        return repository.search(query.trim()).stream().map(ProductDto::from).toList(); // прибираємо пробіли по краях і шукаємо
    }

    public ProductDto findById(Long id) { // один товар за id
        return repository.findById(id) // шукаємо в репозиторії
                .map(ProductDto::from) // перетворюємо на DTO
                .orElseThrow(() -> new ProductNotFoundException(id)); // немає товару → виняток (404)
    }

    public ProductDto create(ProductRequest request) { // створити товар
        return ProductDto.from(repository.save(request.toProduct(null))); // id = null, репозиторій видасть новий
    }

    public ProductDto update(Long id, ProductRequest request) { // оновити товар
        findById(id); // 404, якщо немає
        return ProductDto.from(repository.save(request.toProduct(id))); // зберігаємо з тим самим id
    }

    public void delete(Long id) { // видалити товар
        if (!repository.deleteById(id)) { // якщо видалити не вдалося
            throw new ProductNotFoundException(id); // то товару не було → 404
        }
        reviews.deleteByProductId(id); // видаляємо відгуки товару, інакше лишаться «сироти» в MongoDB
    }
}
