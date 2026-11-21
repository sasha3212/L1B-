package com.ua.cosmetics.service; // пакет сервісів

import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.repository.ProductRepository; // інтерфейс сховища товарів
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import org.springframework.stereotype.Service; // бін шару логіки

import java.util.List; // список

/** Бізнес-логіка товарів. */
@Service // бін шару логіки
public class ProductService { // сервіс товарів

    private final ProductRepository repository; // репозиторій, з яким працює сервіс

    public ProductService(ProductRepository repository) { // Spring передає репозиторій у конструктор
        this.repository = repository; // запам'ятовуємо репозиторій
    }

    public List<ProductDto> findAll() { // усі товари
        return repository.findAll().stream().map(ProductDto::from).toList(); // беремо товари і перетворюємо на DTO
    }

    public ProductDto findById(Long id) { // один товар за id
        return repository.findById(id) // шукаємо в репозиторії
                .map(ProductDto::from) // перетворюємо на DTO
                .orElseThrow(() -> new ProductNotFoundException(id)); // немає товару → виняток (404)
    }
}
