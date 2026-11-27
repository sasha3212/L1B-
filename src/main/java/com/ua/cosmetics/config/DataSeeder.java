package com.ua.cosmetics.config;

import com.ua.cosmetics.domain.Product;
import com.ua.cosmetics.repository.jpa.ProductJpaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Додає стартові товари, лише якщо таблиця порожня. */
@Component
@Profile("!inmemory")
public class DataSeeder implements CommandLineRunner {

    private final ProductJpaRepository jpa;

    public DataSeeder(ProductJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void run(String... args) {
        if (jpa.count() > 0) {
            return;
        }
        jpa.save(new Product(null, "Зволожувальний крем", "Nivea", "Догляд за обличчям", new BigDecimal("189.00"), "Легкий крем для щоденного догляду."));
        jpa.save(new Product(null, "Туш для вій", "Maybelline", "Макіяж", new BigDecimal("320.00"), "Об'єм і подовження вій."));
        jpa.save(new Product(null, "Шампунь", "L'Oreal", "Догляд за волоссям", new BigDecimal("215.50"), "Для фарбованого волосся."));
    }
}
