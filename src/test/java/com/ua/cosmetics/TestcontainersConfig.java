package com.ua.cosmetics; // пакет тестів

import org.springframework.boot.test.context.TestConfiguration; // конфігурація лише для тестів
import org.springframework.boot.testcontainers.service.connection.ServiceConnection; // автопідключення до контейнера
import org.springframework.context.annotation.Bean; // метод створює бін
import org.testcontainers.containers.PostgreSQLContainer; // PostgreSQL у Docker-контейнері

/** Справжній PostgreSQL у Docker для тестів. @ServiceConnection сам налаштовує datasource. */
@TestConfiguration(proxyBeanMethods = false) // конфігурація для тестів
public class TestcontainersConfig { // клас з контейнером бази

    @Bean // результат методу стає біном Spring
    @ServiceConnection // Spring сам бере адресу, логін і пароль з контейнера
    PostgreSQLContainer<?> postgres() { // бін-контейнер PostgreSQL
        return new PostgreSQLContainer<>("postgres:16-alpine"); // той самий образ, що в docker-compose
    }
}
