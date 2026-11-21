package com.ua.cosmetics.repository;

import com.ua.cosmetics.domain.Product;

import java.util.List;
import java.util.Optional;

/** Сховище товарів. Сервіс знає лише цей інтерфейс. */
public interface ProductRepository {
    List<Product> findAll();

    Optional<Product> findById(Long id);

    Product save(Product product);
}
