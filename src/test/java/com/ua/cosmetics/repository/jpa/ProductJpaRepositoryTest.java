package com.ua.cosmetics.repository.jpa; // пакет тестів

import com.ua.cosmetics.TestcontainersConfig; // наш конфіг з PostgreSQL у Docker
import com.ua.cosmetics.domain.Product; // сутність товару
import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.beans.factory.annotation.Autowired; // Spring сам передає залежність
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase; // налаштування тестової бази
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest; // тест лише JPA-шару
import org.springframework.context.annotation.Import; // підключає додаткову конфігурацію
import org.springframework.data.domain.PageRequest; // запит на конкретну сторінку

import static org.assertj.core.api.Assertions.assertThat; // перевірка значення

/** Тести запитів на справжньому PostgreSQL з даними з Liquibase (12 товарів). */
@DataJpaTest // тест лише JPA-шару
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // не підміняти базу на H2
@Import(TestcontainersConfig.class) // справжній PostgreSQL у Docker
class ProductJpaRepositoryTest { // клас тестів репозиторію

    @Autowired // Spring передає залежність
    ProductJpaRepository jpa; // репозиторій, який тестуємо

    @Test // це тест
    void searchFindsByWordInName() { // пошук за словом у назві
        assertThat(jpa.search("крем")).extracting(Product::getName) // шукаємо «крем»
                .contains("Зволожувальний крем", "Тональний крем"); // знайдено обидва креми
    }

    @Test // це тест
    void searchFindsByBrandAndRequiresAllWords() { // усі слова мають збігтися
        assertThat(jpa.search("nivea гель")).extracting(Product::getName).containsExactly("Гель для душу"); // «nivea гель» → лише гель для душу
    }

    @Test // це тест
    void searchFindsNothingForUnknownWord() { // невідоме слово
        assertThat(jpa.search("трактор")).isEmpty(); // нічого не знайдено
    }

    @Test // це тест
    void cheapViewHasOnlyProductsUnder200() { // VIEW
        assertThat(jpa.findCheap(PageRequest.of(0, 50)).getContent()) // беремо всі дешеві товари
                .allMatch(p -> p.getPrice().intValue() < 200); // усі дешевші за 200
    }

    @Test // це тест
    void countByBrandCallsFunction() { // функція БД
        assertThat(jpa.countByBrand("nivea")).isEqualTo(3); // у Nivea три товари
    }

    @Test // це тест
    void categoryPage() { // сторінка категорії
        assertThat(jpa.findByCategoryIgnoreCase("макіяж", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(4); // у макіяжі чотири товари
    }
}
