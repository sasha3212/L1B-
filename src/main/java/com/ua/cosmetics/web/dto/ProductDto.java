package com.ua.cosmetics.web.dto;

import com.ua.cosmetics.domain.Product;

import java.math.BigDecimal;

/** Те, що API віддає клієнту. */
public record ProductDto(Long id, String name, String brand, String category,
                         BigDecimal price, String description) {

    public static ProductDto from(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getBrand(), p.getCategory(),
                p.getPrice(), p.getDescription());
    }
}
