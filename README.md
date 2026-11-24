# Магазин косметики

Навчальний REST API на Spring Boot 3.4 / Java 21.

Запуск: `./mvnw spring-boot:run`, далі `http://localhost:8080`.

## Тести (ПЗ 1.4)

`./mvnw test`

- `ProductServiceTest` — юніт-тести сервісу з Mockito (репозиторій — мок).
- `ProductControllerTest` — `@WebMvcTest`: статуси 200/201/400/404 і формат помилки.

Формат помилки: `{"status":400,"message":"Помилка валідації","details":["name: назва обов'язкова"]}`.
