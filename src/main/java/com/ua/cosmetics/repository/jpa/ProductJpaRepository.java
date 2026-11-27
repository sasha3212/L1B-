package com.ua.cosmetics.repository.jpa;

import com.ua.cosmetics.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Spring Data сам пише реалізацію; запит findBy... будується з назви методу. */
public interface ProductJpaRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryIgnoreCaseOrderById(String category);
}
