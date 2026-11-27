package com.ua.cosmetics.repository.jpa; // пакет JPA-репозиторіїв

import com.ua.cosmetics.domain.Product; // сутність товару
import org.springframework.data.jpa.repository.JpaRepository; // готовий репозиторій Spring Data

import java.util.List; // список

/** Spring Data сам пише реалізацію; запит findBy... будується з назви методу. */
public interface ProductJpaRepository extends JpaRepository<Product, Long> { // Spring Data пише реалізацію сам; Product — сутність, Long — тип id

    List<Product> findByCategoryIgnoreCaseOrderById(String category); // WHERE lower(category) = lower(?) ORDER BY id
}
