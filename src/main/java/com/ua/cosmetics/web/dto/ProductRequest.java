package com.ua.cosmetics.web.dto; // пакет DTO

import com.ua.cosmetics.domain.Product; // сутність товару
import jakarta.validation.constraints.DecimalMin; // мінімальне значення числа
import jakarta.validation.constraints.NotBlank; // рядок не порожній
import jakarta.validation.constraints.NotNull; // значення не null
import jakarta.validation.constraints.Size; // обмеження довжини

import java.math.BigDecimal; // точне десяткове число для грошей

/** Тіло запиту POST і PUT. Перевіряється через @Valid. */
public record ProductRequest( // тіло POST/PUT: дані товару без id
        @NotBlank(message = "назва обов'язкова") String name, // назва не може бути порожньою
        @NotBlank(message = "бренд обов'язковий") String brand, // бренд не може бути порожнім
        @NotBlank(message = "категорія обов'язкова") String category, // категорія не може бути порожньою
        @NotNull(message = "ціна обов'язкова") // ціна обов'язкова
        @DecimalMin(value = "0.01", message = "ціна має бути більшою за 0") BigDecimal price, // ціна більша за 0
        @Size(max = 1000, message = "опис до 1000 символів") String description) { // опис не довший за 1000 символів

    public Product toProduct(Long id) { // перетворення запиту на Product
        return new Product(id, name, brand, category, price, description); // id передаємо окремо (null для нового)
    }
}
