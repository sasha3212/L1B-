package com.ua.cosmetics.repository;

import com.ua.cosmetics.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Звичайний юніт-тест без Spring: репозиторій створюємо через new. */
class InMemoryProductRepositoryTest {

    InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository(); // 3 стартові товари
    }

    @Test
    void startsWithThreeProductsSortedById() {
        assertThat(repository.findAll()).extracting(Product::getId).containsExactly(1L, 2L, 3L);
    }

    @Test
    void saveNewGivesNextId() {
        Product saved = repository.save(new Product(null, "Помада", "MAC", "Макіяж", new BigDecimal("650"), null));
        assertThat(saved.getId()).isEqualTo(4L);
        assertThat(repository.findById(4L)).isPresent();
    }

    @Test
    void findByCategoryIgnoresCase() {
        assertThat(repository.findByCategory("МАКІЯЖ")).extracting(Product::getName).containsExactly("Туш для вій");
    }

    @Test
    void deleteReturnsFalseForMissingId() {
        assertThat(repository.deleteById(1L)).isTrue();
        assertThat(repository.deleteById(1L)).isFalse();
        assertThat(repository.findById(1L)).isEmpty();
    }
}
