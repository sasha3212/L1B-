# Магазин косметики

Навчальний REST API на Spring Boot 3.4 / Java 21.

Кожне ПЗ — окрема гілка, злита в `main`: `pz1-1`, `pz1-2`, `pz1-4`, `pz1-5`, `pz2-1`, `pz2-3`, `pz2-5`.
Подивитись стан після ПЗ: `git checkout pz2-1`. Приклади запитів — у `requests.md`.

Запуск:

```bash
docker compose up -d        # PostgreSQL
./mvnw spring-boot:run      # застосунок на http://localhost:8080
```

## PostgreSQL і JPA (ПЗ 2.1)

- `Product` — JPA-сутність, таблиця `products`.
- `ProductJpaRepository` — Spring Data; `JpaProductRepository` (`@Primary`) реалізує наш `ProductRepository`.
- Сервіс і контролер не змінились: вони залежать від інтерфейсу (DIP).
- `ProductApiIntegrationTest` перевіряє запис у справжній PostgreSQL (Testcontainers, потрібен Docker).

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
| `JpaProductRepository` | `ProductApiIntegrationTest` | запис у PostgreSQL |
| `ProductJpaRepository` | `ProductJpaRepositoryTest` | пошук, view, функція, фільтр (ПЗ 2.5) |
| `ProductDto`, `ProductRequest` | через тести сервісу і контролера | перетворення з/у `Product` |

Не покрито: запуск `main` (лише `contextLoads`).

## Liquibase, пагінація, view і функція (ПЗ 2.3)

- Схему і дані створює Liquibase (`src/main/resources/db/changelog`), Hibernate лише перевіряє (`ddl-auto: validate`).
  - `001` — таблиця `products`, `002` — 12 товарів, `003` — view `products_cheap` і функція `count_products_by_brand`.
- `GET /api/products/page?page=0&size=5&sort=price,desc&category=...` — сторінка (`size` не більше 50).
- `GET /api/products/cheap` — товари дешевші за 200 грн із view.
- `GET /api/products/count?brand=Nivea` — виклик функції БД.
- In-memory репозиторій прибрано: дані тепер лише в базі.

## Повнотекстовий пошук (ПЗ 2.5)

- Міграція `004`: згенерована колонка `search_vector` (tsvector) + GIN-індекс. Тригер не потрібен — колонка `GENERATED ALWAYS ... STORED`.
- `GET /api/products/search?q=крем` — шукає за словами в назві, бренді й описі; спершу найрелевантніші (`ts_rank`).
- `ProductJpaRepositoryTest` (`@DataJpaTest`) перевіряє запити на справжньому PostgreSQL.
