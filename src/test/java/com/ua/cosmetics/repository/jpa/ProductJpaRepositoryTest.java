package com.ua.cosmetics.repository.jpa;

import com.ua.cosmetics.TestcontainersConfig;
import com.ua.cosmetics.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

/** Тести запитів на справжньому PostgreSQL з даними з Liquibase (12 товарів). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfig.class)
class ProductJpaRepositoryTest {

    @Autowired
    ProductJpaRepository jpa;

    @Test
    void searchFindsByWordInName() {
        assertThat(jpa.search("крем")).extracting(Product::getName)
                .contains("Зволожувальний крем", "Тональний крем");
    }

    @Test
    void searchFindsByBrandAndRequiresAllWords() {
        assertThat(jpa.search("nivea гель")).extracting(Product::getName).containsExactly("Гель для душу");
    }

    @Test
    void searchFindsNothingForUnknownWord() {
        assertThat(jpa.search("трактор")).isEmpty();
    }

    @Test
    void cheapViewHasOnlyProductsUnder200() {
        assertThat(jpa.findCheap(PageRequest.of(0, 50)).getContent())
                .allMatch(p -> p.getPrice().intValue() < 200);
    }

    @Test
    void countByBrandCallsFunction() {
        assertThat(jpa.countByBrand("nivea")).isEqualTo(3);
    }

    @Test
    void categoryPage() {
        assertThat(jpa.findByCategoryIgnoreCase("макіяж", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(4);
    }
}
