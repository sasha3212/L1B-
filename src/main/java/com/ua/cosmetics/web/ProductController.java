package com.ua.cosmetics.web; // пакет веб-шару

import com.ua.cosmetics.service.ProductService; // сервіс товарів
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import com.ua.cosmetics.web.dto.ProductRequest; // DTO тіла запиту POST/PUT
import jakarta.validation.Valid; // запускає перевірку об'єкта
import org.springframework.http.HttpStatus; // HTTP-статуси (200, 404...)
import org.springframework.web.bind.annotation.DeleteMapping; // обробник DELETE
import org.springframework.web.bind.annotation.GetMapping; // обробник GET
import org.springframework.web.bind.annotation.PathVariable; // значення зі шляху URL
import org.springframework.web.bind.annotation.PostMapping; // обробник POST
import org.springframework.web.bind.annotation.PutMapping; // обробник PUT
import org.springframework.web.bind.annotation.RequestBody; // тіло запиту (JSON)
import org.springframework.web.bind.annotation.RequestMapping; // спільний префікс шляху
import org.springframework.web.bind.annotation.RequestParam; // параметр після ? в URL
import org.springframework.web.bind.annotation.ResponseStatus; // задає HTTP-статус відповіді
import org.springframework.web.bind.annotation.RestController; // контролер, що повертає JSON

import java.util.List; // список

/**
 * GET    /api/products?category=..  → товари (фільтр необов'язковий)
 * GET    /api/products/{id}         → один товар
 * POST   /api/products              → створити, 201
 * PUT    /api/products/{id}         → оновити, 200
 * DELETE /api/products/{id}         → видалити, 204
 * Немає id → 404, некоректні дані → 400 (див. GlobalExceptionHandler).
 */
@RestController // контролер, відповіді перетворюються на JSON
@RequestMapping("/api/products") // усі шляхи починаються з /api/products
public class ProductController { // контролер товарів

    private final ProductService service; // сервіс, з яким працює контролер

    public ProductController(ProductService service) { // Spring передає сервіс у конструктор
        this.service = service; // запам'ятовуємо сервіс
    }

    @GetMapping // GET /api/products
    public List<ProductDto> list(@RequestParam(required = false) String category) { // category необов'язковий параметр після ?
        return service.findAll(category); // передаємо фільтр у сервіс
    }

    @GetMapping("/{id}") // GET /api/products/{id}
    public ProductDto getOne(@PathVariable Long id) { // id береться зі шляху
        return service.findById(id); // повертаємо один товар
    }

    @PostMapping // POST /api/products
    @ResponseStatus(HttpStatus.CREATED) // статус 201 Created
    public ProductDto create(@Valid @RequestBody ProductRequest request) { // @Valid перевіряє поля ProductRequest
        return service.create(request); // створюємо товар
    }

    @PutMapping("/{id}") // PUT /api/products/{id}
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) { // @Valid перевіряє поля ProductRequest
        return service.update(id, request); // оновлюємо товар
    }

    @DeleteMapping("/{id}") // DELETE /api/products/{id}
    @ResponseStatus(HttpStatus.NO_CONTENT) // статус 204 No Content
    public void delete(@PathVariable Long id) { // видалення товару
        service.delete(id); // видаляємо
    }
}
