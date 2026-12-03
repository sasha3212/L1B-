package com.ua.cosmetics.repository;

import com.ua.cosmetics.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/** Сховище товарів. Сервіс знає лише цей інтерфейс. */
public interface ProductRepository {
    List<Product> findAll();

    Optional<Product> findById(Long id);

    List<Product> findByCategory(String category);

    Page<Product> findPage(String category, Pageable pageable);

    Page<Product> findCheap(Pageable pageable);

    long countByBrand(String brand);

    List<Product> search(String query);

    Product save(Product product);

    /** true — видалили, false — такого id не було. */
    boolean deleteById(Long id);
}
