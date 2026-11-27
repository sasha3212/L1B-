package com.ua.cosmetics.repository; // пакет репозиторіїв

import com.ua.cosmetics.domain.Product; // сутність товару
import org.springframework.context.annotation.Profile; // бін лише для певного профілю
import org.springframework.stereotype.Repository; // бін шару даних

import java.math.BigDecimal; // точне десяткове число для грошей
import java.util.ArrayList; // список на масиві
import java.util.List; // список
import java.util.Map; // словник ключ → значення
import java.util.Optional; // контейнер «значення може бути відсутнє»
import java.util.concurrent.ConcurrentHashMap; // потокобезпечний словник
import java.util.concurrent.atomic.AtomicLong; // потокобезпечний лічильник

/**
 * Товари в пам'яті (Map). Працює лише з профілем inmemory:
 * ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
 */
@Repository // бін шару даних
@Profile("inmemory") // працює лише з профілем inmemory
public class InMemoryProductRepository implements ProductRepository { // сховище товарів у пам'яті

    private final Map<Long, Product> store = new ConcurrentHashMap<>(); // словник id → товар
    private final AtomicLong nextId = new AtomicLong(1); // лічильник для наступного id

    public InMemoryProductRepository() { // конструктор: додаємо стартові товари
        save(new Product(null, "Зволожувальний крем", "Nivea", "Догляд за обличчям", new BigDecimal("189.00"), "Легкий крем для щоденного догляду.")); // перший товар
        save(new Product(null, "Туш для вій", "Maybelline", "Макіяж", new BigDecimal("320.00"), "Об'єм і подовження вій.")); // другий товар
        save(new Product(null, "Шампунь", "L'Oreal", "Догляд за волоссям", new BigDecimal("215.50"), "Для фарбованого волосся.")); // третій товар
    }

    @Override // реалізація методу з інтерфейсу
    public List<Product> findAll() { // усі товари
        List<Product> all = new ArrayList<>(store.values()); // копіюємо значення в список
        all.sort((a, b) -> a.getId().compareTo(b.getId())); // сортуємо за id
        return all; // повертаємо список
    }

    @Override // реалізація методу з інтерфейсу
    public List<Product> findByCategory(String category) { // товари однієї категорії
        return findAll().stream() // беремо всі товари
                .filter(p -> p.getCategory().equalsIgnoreCase(category)) // залишаємо лише потрібну категорію, без урахування регістру
                .toList(); // збираємо в список
    }

    @Override // реалізація методу з інтерфейсу
    public boolean deleteById(Long id) { // видалення за id
        return store.remove(id) != null; // true, якщо товар був і його видалили
    }

    @Override // реалізація методу з інтерфейсу
    public Optional<Product> findById(Long id) { // пошук за id
        return Optional.ofNullable(store.get(id)); // Optional.empty(), якщо товару немає
    }

    @Override // реалізація методу з інтерфейсу
    public Product save(Product product) { // збереження товару
        if (product.getId() == null) { // якщо id ще немає (новий товар)
            product.setId(nextId.getAndIncrement()); // видаємо наступний id
        }
        store.put(product.getId(), product); // кладемо товар у словник
        return product; // повертаємо збережений товар
    }
}
