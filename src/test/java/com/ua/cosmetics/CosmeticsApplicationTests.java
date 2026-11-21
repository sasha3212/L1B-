package com.ua.cosmetics; // пакет тестів

import org.junit.jupiter.api.Test; // позначає метод як тест
import org.springframework.boot.test.context.SpringBootTest; // тест з повним контекстом Spring

@SpringBootTest // тест з повним контекстом Spring
class CosmeticsApplicationTests { // перевірка, що застосунок стартує

    @Test // це тест
    void contextLoads() { // тест: контекст піднявся без помилок
    }
}
