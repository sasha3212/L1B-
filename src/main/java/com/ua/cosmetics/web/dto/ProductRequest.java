package com.ua.cosmetics.web.dto;

import com.ua.cosmetics.domain.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Тіло запиту POST і PUT. Перевіряється через @Valid. */
public record ProductRequest(
        @NotBlank(message = "назва обов'язкова") String name,
        @NotBlank(message = "бренд обов'язковий") String brand,
        @NotBlank(message = "категорія обов'язкова") String category,
        @NotNull(message = "ціна обов'язкова")
        @DecimalMin(value = "0.01", message = "ціна має бути більшою за 0") BigDecimal price,
        @Size(max = 1000, message = "опис до 1000 символів") String description) {

    public Product toProduct(Long id) {
        return new Product(id, name, brand, category, price, description);
    }
}
