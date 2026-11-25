package com.ua.cosmetics.repository; // пакет тестів репозиторію

import com.ua.cosmetics.domain.Product; // сутність товару
import org.junit.jupiter.api.BeforeEach; // метод, що виконується перед кожним тестом
import org.junit.jupiter.api.Test; // позначає метод як тест

import java.math.BigDecimal; // точне десяткове число для грошей

import static org.assertj.core.api.Assertions.assertThat; // перевірка значення

/** Звичайний юніт-тест без Spring: репозиторій створюємо через new. */
class InMemoryProductRepositoryTest { // клас тестів репозиторію в пам'яті

    InMemoryProductRepository repository; // репозиторій, який тестуємо

    @BeforeEach // виконується перед кожним тестом
    void setUp() { // підготовка
        repository = new InMemoryProductRepository(); // 3 стартові товари
    }

    @Test // це тест
    void startsWithThreeProductsSortedById() { // на старті три товари з id 1, 2, 3
        assertThat(repository.findAll()).extracting(Product::getId).containsExactly(1L, 2L, 3L); // перевіряємо id
    }

    @Test // це тест
    void saveNewGivesNextId() { // новий товар отримує наступний id
        Product saved = repository.save(new Product(null, "Помада", "MAC", "Макіяж", new BigDecimal("650"), null)); // зберігаємо новий товар
        assertThat(saved.getId()).isEqualTo(4L); // отримав id 4
        assertThat(repository.findById(4L)).isPresent(); // його можна знайти
    }

    @Test // це тест
    void findByCategoryIgnoresCase() { // фільтр не залежить від регістру
        assertThat(repository.findByCategory("МАКІЯЖ")).extracting(Product::getName).containsExactly("Туш для вій"); // шукаємо великими літерами
    }

    @Test // це тест
    void deleteReturnsFalseForMissingId() { // видалення неіснуючого → false
        assertThat(repository.deleteById(1L)).isTrue(); // перше видалення успішне
        assertThat(repository.deleteById(1L)).isFalse(); // друге — ні, товару вже немає
        assertThat(repository.findById(1L)).isEmpty(); // товар справді зник
    }
}
