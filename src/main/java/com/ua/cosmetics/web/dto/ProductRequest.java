package com.ua.cosmetics.web.dto;

import com.ua.cosmetics.domain.Product;

import java.math.BigDecimal;

/** Тіло запиту POST і PUT. */
public record ProductRequest(String name, String brand, String category,
                             BigDecimal price, String description) {

    public Product toProduct(Long id) {
        return new Product(id, name, brand, category, price, description);
    }
}
