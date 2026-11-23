package com.ua.cosmetics.web.dto; // пакет DTO

import com.ua.cosmetics.domain.Product; // сутність товару

import java.math.BigDecimal; // точне десяткове число для грошей

/** Тіло запиту POST і PUT. */
public record ProductRequest(String name, String brand, String category, // тіло POST/PUT: дані товару без id
                             BigDecimal price, String description) { // ціна й опис

    public Product toProduct(Long id) { // перетворення запиту на Product
        return new Product(id, name, brand, category, price, description); // id передаємо окремо (null для нового)
    }
}
