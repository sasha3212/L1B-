package com.ua.cosmetics.config; // пакет конфігурації

import com.ua.cosmetics.domain.Product; // сутність товару
import com.ua.cosmetics.repository.jpa.ProductJpaRepository; // Spring Data репозиторій
import org.springframework.boot.CommandLineRunner; // код, що виконується після старту
import org.springframework.context.annotation.Profile; // бін лише для певного профілю
import org.springframework.stereotype.Component; // звичайний бін Spring

import java.math.BigDecimal; // точне десяткове число для грошей

/** Додає стартові товари, лише якщо таблиця порожня. */
@Component // бін Spring
@Profile("!inmemory") // працює в усіх профілях, крім inmemory
public class DataSeeder implements CommandLineRunner { // виконується один раз після старту

    private final ProductJpaRepository jpa; // Spring Data репозиторій

    public DataSeeder(ProductJpaRepository jpa) { // Spring передає репозиторій у конструктор
        this.jpa = jpa; // запам'ятовуємо репозиторій
    }

    @Override // реалізація методу з інтерфейсу
    public void run(String... args) { // метод, що виконується після старту
        if (jpa.count() > 0) { // якщо в таблиці вже є товари
            return; // нічого не додаємо
        }
        jpa.save(new Product(null, "Зволожувальний крем", "Nivea", "Догляд за обличчям", new BigDecimal("189.00"), "Легкий крем для щоденного догляду.")); // перший товар
        jpa.save(new Product(null, "Туш для вій", "Maybelline", "Макіяж", new BigDecimal("320.00"), "Об'єм і подовження вій.")); // другий товар
        jpa.save(new Product(null, "Шампунь", "L'Oreal", "Догляд за волоссям", new BigDecimal("215.50"), "Для фарбованого волосся.")); // третій товар
    }
}
