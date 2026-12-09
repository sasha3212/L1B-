package com.ua.cosmetics.service; // пакет тестів сервісу

import com.ua.cosmetics.domain.Product; // сутність товару
import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.repository.ProductRepository; // інтерфейс сховища товарів
import com.ua.cosmetics.repository.mongo.ReviewRepository; // відгуки в MongoDB
import com.ua.cosmetics.web.dto.ProductRequest; // DTO тіла запиту POST/PUT
import org.junit.jupiter.api.Test; // позначає метод як тест
import org.junit.jupiter.api.extension.ExtendWith; // підключає розширення JUnit
import org.mockito.InjectMocks; // створює об'єкт і передає в нього моки
import org.mockito.Mock; // створює мок (фальшивий об'єкт)
import org.mockito.junit.jupiter.MockitoExtension; // розширення Mockito для JUnit 5

import java.math.BigDecimal; // точне десяткове число для грошей
import java.util.List; // список
import java.util.Optional; // контейнер «значення може бути відсутнє»

import static org.assertj.core.api.Assertions.assertThat; // перевірка значення
import static org.assertj.core.api.Assertions.assertThatThrownBy; // перевірка, що кинуто виняток
import static org.mockito.ArgumentMatchers.any; // будь-який аргумент
import static org.mockito.Mockito.never; // жодного разу
import static org.mockito.Mockito.verify; // перевірка виклику методу мока
import static org.mockito.Mockito.when; // налаштування відповіді мока

/** Юніт-тести сервісу: репозиторій підмінено моком. */
@ExtendWith(MockitoExtension.class) // підключаємо Mockito
class ProductServiceTest { // клас тестів сервісу

    @Mock // створюємо мок
    ProductRepository repository; // фальшивий репозиторій

    @Mock // створюємо мок
    ReviewRepository reviews; // фальшивий репозиторій відгуків

    @InjectMocks // створюємо сервіс і передаємо в нього мок
    ProductService service; // сервіс, який тестуємо

    private final Product cream = new Product(1L, "Крем", "Nivea", "Обличчя", new BigDecimal("100"), null); // тестовий товар
    private final ProductRequest request = new ProductRequest("Крем", "Nivea", "Обличчя", new BigDecimal("100"), null); // тестовий запит

    @Test // це тест
    void findAllWithoutCategoryReturnsAll() { // без категорії → усі товари
        when(repository.findAll()).thenReturn(List.of(cream)); // мок повертає один товар
        assertThat(service.findAll(null)).hasSize(1); // сервіс повернув один товар
    }

    @Test // це тест
    void findAllWithCategoryUsesFilter() { // з категорією → фільтр
        when(repository.findByCategory("Обличчя")).thenReturn(List.of(cream)); // мок повертає товар для категорії
        assertThat(service.findAll("Обличчя")).extracting("name").containsExactly("Крем"); // у результаті товар «Крем»
    }

    @Test // це тест
    void findByIdReturnsProduct() { // знайдено товар за id
        when(repository.findById(1L)).thenReturn(Optional.of(cream)); // мок знаходить товар
        assertThat(service.findById(1L).brand()).isEqualTo("Nivea"); // бренд правильний
    }

    @Test // це тест
    void findByIdThrowsWhenMissing() { // товару немає → виняток
        when(repository.findById(9L)).thenReturn(Optional.empty()); // мок нічого не знаходить
        assertThatThrownBy(() -> service.findById(9L)).isInstanceOf(ProductNotFoundException.class); // очікуємо ProductNotFoundException
    }

    @Test // це тест
    void createSavesProduct() { // створення зберігає товар
        when(repository.save(any())).thenReturn(cream); // мок зберігає і повертає товар
        assertThat(service.create(request).id()).isEqualTo(1L); // у відповіді id = 1
    }

    @Test // це тест
    void updateMissingDoesNotSave() { // оновлення неіснуючого не зберігає
        when(repository.findById(9L)).thenReturn(Optional.empty()); // мок нічого не знаходить
        assertThatThrownBy(() -> service.update(9L, request)).isInstanceOf(ProductNotFoundException.class); // очікуємо виняток
        verify(repository, never()).save(any()); // save жодного разу не викликали
    }

    @Test // це тест
    void deleteMissingThrows() { // видалення неіснуючого → виняток
        when(repository.deleteById(9L)).thenReturn(false); // мок каже «не видалено»
        assertThatThrownBy(() -> service.delete(9L)).isInstanceOf(ProductNotFoundException.class); // очікуємо виняток
    }
}
