# Магазин косметики

Навчальний REST API на Spring Boot 3.4 / Java 21.

Запуск: `./mvnw spring-boot:run`, далі `http://localhost:8080`.

## Тести (ПЗ 1.4)

`./mvnw test`

- `ProductServiceTest` — юніт-тести сервісу з Mockito (репозиторій — мок).
- `ProductControllerTest` — `@WebMvcTest`: статуси 200/201/400/404 і формат помилки.

Формат помилки: `{"status":400,"message":"Помилка валідації","details":["name: назва обов'язкова"]}`.

## Покриття тестами (ПЗ 1.5)

| Клас | Тест | Що перевірено |
|---|---|---|
| `ProductService` | `ProductServiceTest` | список, фільтр, пошук за id, створення, 404 при оновленні й видаленні |
| `ProductController` + `GlobalExceptionHandler` | `ProductControllerTest` | 200, 201, 400 (валідація, JSON, тип id), 404 |
| `InMemoryProductRepository` | `InMemoryProductRepositoryTest` | стартові дані, новий id, фільтр без регістру, видалення |
| `ProductDto`, `ProductRequest` | через тести сервісу і контролера | перетворення з/у `Product` |

Не покрито: запуск `main` (лише `contextLoads`).
