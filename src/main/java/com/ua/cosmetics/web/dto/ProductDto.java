package com.ua.cosmetics.web.dto; // пакет DTO

import com.ua.cosmetics.domain.Product; // сутність товару

import java.math.BigDecimal; // точне десяткове число для грошей

/** Те, що API віддає клієнту. */
public record ProductDto(Long id, String name, String brand, String category, // record: незмінний об'єкт з полями, геттерами, equals
                         BigDecimal price, String description) { // ціна й опис

    public static ProductDto from(Product p) { // перетворення Product → ProductDto
        return new ProductDto(p.getId(), p.getName(), p.getBrand(), p.getCategory(), // копіюємо поля
                p.getPrice(), p.getDescription()); // решта полів
    }
}
