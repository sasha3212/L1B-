# Запити до API магазину косметики

Запуск: `./mvnw spring-boot:run`. База: `http://localhost:8080`.

## Усі товари

```bash
curl -s http://localhost:8080/api/products
```

## Один товар

```bash
curl -s http://localhost:8080/api/products/1
curl -i http://localhost:8080/api/products/999   # 404
```
