package com.ua.cosmetics.repository;

import com.ua.cosmetics.domain.Product;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Товари в пам'яті (Map). Працює лише з профілем inmemory:
 * ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
 */
@Repository
@Profile("inmemory")
public class InMemoryProductRepository implements ProductRepository {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public InMemoryProductRepository() {
        save(new Product(null, "Зволожувальний крем", "Nivea", "Догляд за обличчям", new BigDecimal("189.00"), "Легкий крем для щоденного догляду."));
        save(new Product(null, "Туш для вій", "Maybelline", "Макіяж", new BigDecimal("320.00"), "Об'єм і подовження вій."));
        save(new Product(null, "Шампунь", "L'Oreal", "Догляд за волоссям", new BigDecimal("215.50"), "Для фарбованого волосся."));
    }

    @Override
    public List<Product> findAll() {
        List<Product> all = new ArrayList<>(store.values());
        all.sort((a, b) -> a.getId().compareTo(b.getId()));
        return all;
    }

    @Override
    public List<Product> findByCategory(String category) {
        return findAll().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(nextId.getAndIncrement());
        }
        store.put(product.getId(), product);
        return product;
    }
}
