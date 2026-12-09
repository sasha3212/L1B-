package com.ua.cosmetics; // пакет тестів

import org.springframework.boot.test.context.TestConfiguration; // конфігурація лише для тестів
import org.springframework.boot.testcontainers.service.connection.ServiceConnection; // автопідключення до контейнера
import org.springframework.context.annotation.Bean; // метод створює бін
import org.testcontainers.containers.MongoDBContainer; // MongoDB у Docker-контейнері

/** Справжній MongoDB у Docker для тестів. Окремо від PostgreSQL, щоб JPA-тести його не піднімали. */
@TestConfiguration(proxyBeanMethods = false) // конфігурація для тестів
public class MongoContainerConfig { // клас з контейнером MongoDB

    @Bean // результат методу стає біном Spring
    @ServiceConnection // Spring сам підставляє spring.data.mongodb.uri з контейнера
    MongoDBContainer mongoContainer() { // бін-контейнер MongoDB (назва «mongo» вже зайнята Spring Boot)
        return new MongoDBContainer("mongo:7"); // той самий образ, що в docker-compose
    }
}
