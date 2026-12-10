# Магазин косметики

[![CI](https://github.com/sasha3212/L1B-/actions/workflows/ci.yml/badge.svg)](https://github.com/sasha3212/L1B-/actions/workflows/ci.yml)

Навчальний REST API на Spring Boot 3.4 / Java 21.

Кожне ПЗ — окрема гілка, злита в `main`: `pz1-1`, `pz1-2`, `pz1-4`, `pz1-5`, `pz2-1`, `pz2-3`, `pz2-5`, `pz2-6`.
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

## Відгуки в MongoDB (ПЗ 2.6)

Товари лишаються в PostgreSQL, а відгуки на них лежать у MongoDB (колекція `reviews`). Це **polyglot persistence**: кожні дані зберігаються в тій базі, яка їм краще підходить.

**Чому відгуки в MongoDB, а не в PostgreSQL:**
- відгук — самостійний документ (автор, оцінка, текст, дата), його читають цілим, без `JOIN`;
- структура може змінюватись (фото, «корисно/не корисно», відповіді магазину), а в MongoDB для нового поля не потрібна міграція;
- відгуків багато, а суворих зв'язків і транзакцій, як у товарів (ціна `NUMERIC`, VIEW, FTS), вони не потребують.

**Що зроблено:**
- `docker-compose.yml` — додано контейнер `mongo:7`; `pom.xml` — `spring-boot-starter-data-mongodb`.
- `Review` (`@Document("reviews")`, `@Id String id`) і поле `productId` — звичайне число, **не** зовнішній ключ.
- `ReviewRepository extends MongoRepository` — CRUD готовий, плюс похідні методи `findByProductIdOrderByCreatedAtDesc` і `deleteByProductId`.
- `ReviewService` перед додаванням перевіряє, що товар є в PostgreSQL (інакше 404). Так застосунок сам тримає узгодженість двох баз.
- Під час видалення товару `ProductService` видаляє і його відгуки, щоб у MongoDB не лишилось «сиріт».
- `ReviewApiIntegrationTest` — тест на справжніх PostgreSQL і MongoDB (Testcontainers). Перед кожним тестом колекція очищається.

| Метод і шлях | Що робить | Код |
|---|---|---|
| `GET /api/products/{id}/reviews` | відгуки товару, найновіші першими | 200 / 404 |
| `POST /api/products/{id}/reviews` | додати відгук | 201 / 400 / 404 |
| `DELETE /api/reviews/{reviewId}` | видалити відгук | 204 / 404 |

## CI-пайплайн (GitHub Actions)

Файл `.github/workflows/ci.yml`. На кожен push і pull request GitHub:
1. завантажує код і ставить JDK 21 (з кешем Maven);
2. виконує `./mvnw -B verify`: компіляція, усі тести (включно з Testcontainers: PostgreSQL і MongoDB у Docker), збірка jar;
3. прикріплює до запуску звіти тестів (`test-reports`) і зібраний jar (`cosmetics-jar`).

Результати: вкладка **Actions** на GitHub, статус видно на значку вгорі README. Запустити вручну можна кнопкою **Run workflow**.
