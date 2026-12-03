# Запити до API магазину косметики

Запуск: `docker compose up -d` і `./mvnw spring-boot:run`. База: `http://localhost:8080`.

## Усі товари

```bash
curl -s http://localhost:8080/api/products
```

## Один товар

```bash
curl -s http://localhost:8080/api/products/1
curl -i http://localhost:8080/api/products/999   # 404
```

## Фільтр за категорією

```bash
curl -s -G --data-urlencode "category=макіяж" http://localhost:8080/api/products
```

## Створити (201)

```bash
curl -s -X POST http://localhost:8080/api/products -H "Content-Type: application/json" \
  -d '{"name":"Помада","brand":"MAC","category":"Макіяж","price":650.00,"description":"Матова"}'
```

## Оновити (200 або 404)

```bash
curl -s -X PUT http://localhost:8080/api/products/1 -H "Content-Type: application/json" \
  -d '{"name":"Крем нічний","brand":"Nivea","category":"Догляд за обличчям","price":210.00,"description":"Для сну"}'
```

## Видалити (204 або 404)

```bash
curl -i -X DELETE http://localhost:8080/api/products/2
```

## Помилки (400)

Усі помилки мають вигляд `{"status":..., "message":"...", "details":[...]}`.

```bash
curl -s -X POST http://localhost:8080/api/products -H "Content-Type: application/json" -d '{"name":"","price":-1}'
```

```json
{"status":400,"message":"Помилка валідації","details":["brand: бренд обов'язковий","category: категорія обов'язкова","name: назва обов'язкова","price: ціна має бути більшою за 0"]}
```

## Сторінка з сортуванням (200 або 400)

```bash
curl -s "http://localhost:8080/api/products/page?page=0&size=5&sort=price,desc"
curl -s "http://localhost:8080/api/products/page?sort=color"   # 400
```

```json
{"content":[{"id":8,"name":"Сонцезахисний крем SPF 50",...}],"page":0,"size":5,"totalElements":12,"totalPages":3}
```

## Дешеві товари (SQL VIEW)

```bash
curl -s "http://localhost:8080/api/products/cheap"
```

## Кількість товарів бренду (функція БД)

```bash
curl -s "http://localhost:8080/api/products/count?brand=Nivea"   # {"brand":"Nivea","count":3}
```

## Повнотекстовий пошук

```bash
curl -s -G --data-urlencode "q=крем" http://localhost:8080/api/products/search
curl -s -G --data-urlencode "q=nivea гель" http://localhost:8080/api/products/search   # лише «Гель для душу»
```
