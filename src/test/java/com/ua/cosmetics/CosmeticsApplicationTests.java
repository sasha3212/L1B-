package com.ua.cosmetics; // пакет тестів

import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.boot.test.context.SpringBootTest; // тест з повним контекстом Spring
import org.springframework.context.annotation.Import; // підключає додаткову конфігурацію

@SpringBootTest // тест з повним контекстом Spring
@Import(TestcontainersConfig.class) // додаємо PostgreSQL з Testcontainers
class CosmeticsApplicationTests { // перевірка, що застосунок стартує

    @Test // це тест
    void contextLoads() { // тест: контекст піднявся без помилок
    }
}
