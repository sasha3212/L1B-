package com.ua.cosmetics.repository.jpa; // пакет JPA-репозиторіїв

import com.ua.cosmetics.domain.Product; // сутність товару
import com.ua.cosmetics.repository.ProductRepository; // інтерфейс сховища товарів
import org.springframework.context.annotation.Primary; // бін за замовчуванням, якщо їх кілька
import org.springframework.data.domain.Page; // сторінка результатів
import org.springframework.data.domain.Pageable; // параметри сторінки: номер, розмір, сортування
import org.springframework.data.domain.Sort; // сортування
import org.springframework.stereotype.Repository; // бін шару даних

import java.util.List; // список
import java.util.Optional; // контейнер «значення може бути відсутнє»

/**
 * Наш ProductRepository поверх PostgreSQL. Сервіс і контролер не змінились —
 * вони залежать від інтерфейсу, а не від реалізації (DIP).
 */
@Repository // бін шару даних
@Primary // цей ProductRepository обирається за замовчуванням
public class JpaProductRepository implements ProductRepository { // наш репозиторій поверх Spring Data

    private final ProductJpaRepository jpa; // Spring Data репозиторій

    public JpaProductRepository(ProductJpaRepository jpa) { // Spring передає його в конструктор
        this.jpa = jpa; // запам'ятовуємо
    }

    @Override // реалізація методу з інтерфейсу
    public List<Product> findAll() { // усі товари
        return jpa.findAll(Sort.by("id")); // сортування за id
    }

    @Override // реалізація методу з інтерфейсу
    public List<Product> findByCategory(String category) { // товари категорії
        return jpa.findByCategoryIgnoreCaseOrderById(category); // запит з назви методу
    }

    @Override // реалізація методу з інтерфейсу
    public Page<Product> findPage(String category, Pageable pageable) { // сторінка товарів
        return (category == null || category.isBlank()) // якщо категорії немає
                ? jpa.findAll(pageable) // то вся таблиця
                : jpa.findByCategoryIgnoreCase(category, pageable); // інакше лише категорія
    }

    @Override // реалізація методу з інтерфейсу
    public Page<Product> findCheap(Pageable pageable) { // дешеві товари
        return jpa.findCheap(pageable); // читаємо VIEW
    }

    @Override // реалізація методу з інтерфейсу
    public long countByBrand(String brand) { // кількість товарів бренду
        return jpa.countByBrand(brand); // викликаємо функцію БД
    }

    @Override // реалізація методу з інтерфейсу
    public List<Product> search(String query) { // пошук
        return jpa.search(query); // повнотекстовий запит
    }

    @Override // реалізація методу з інтерфейсу
    public Optional<Product> findById(Long id) { // пошук за id
        return jpa.findById(id); // готовий метод Spring Data
    }

    @Override // реалізація методу з інтерфейсу
    public Product save(Product product) { // збереження
        return jpa.save(product); // INSERT для нового, UPDATE для існуючого
    }

    @Override // реалізація методу з інтерфейсу
    public boolean deleteById(Long id) { // видалення
        if (!jpa.existsById(id)) { // якщо такого id немає
            return false; // повідомляємо сервісу
        }
        jpa.deleteById(id); // видаляємо
        return true; // видалено
    }
}
