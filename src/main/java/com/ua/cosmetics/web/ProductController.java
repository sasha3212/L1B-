package com.ua.cosmetics.web; // пакет веб-шару

import com.ua.cosmetics.service.ProductService; // сервіс товарів
import com.ua.cosmetics.web.dto.PageDto; // DTO однієї сторінки
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import com.ua.cosmetics.web.dto.ProductRequest; // DTO тіла запиту POST/PUT
import jakarta.validation.Valid; // запускає перевірку об'єкта
import org.springframework.data.domain.Pageable; // параметри сторінки: номер, розмір, сортування
import org.springframework.data.web.PageableDefault; // значення Pageable за замовчуванням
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
import java.util.Map; // словник ключ → значення

/**
 * GET    /api/products?category=..  → товари (фільтр необов'язковий)
 * GET    /api/products/page         → сторінка: ?page=0&size=5&sort=price,desc&category=..
 * GET    /api/products/cheap        → дешевші за 200 грн (SQL VIEW products_cheap)
 * GET    /api/products/count?brand= → кількість товарів бренду (функція БД)
 * GET    /api/products/search?q=    → повнотекстовий пошук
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

    @GetMapping("/page") // GET /api/products/page
    public PageDto<ProductDto> page(@RequestParam(required = false) String category, // сторінка товарів, category необов'язковий
                                    @PageableDefault(size = 5, sort = "id") Pageable pageable) { // page, size, sort з URL; за замовчуванням 5 штук, сортування за id
        return service.findPage(category, pageable); // передаємо в сервіс
    }

    @GetMapping("/cheap") // GET /api/products/cheap
    public PageDto<ProductDto> cheap(@RequestParam(defaultValue = "0") int page, // номер сторінки, за замовчуванням 0
                                     @RequestParam(defaultValue = "5") int size) { // розмір сторінки, за замовчуванням 5
        return service.findCheap(page, size); // дешеві товари з VIEW
    }

    @GetMapping("/count") // GET /api/products/count?brand=...
    public Map<String, Object> count(@RequestParam String brand) { // brand обов'язковий
        return Map.of("brand", brand, "count", service.countByBrand(brand)); // відповідь {"brand":..., "count":...}
    }

    @GetMapping("/search") // GET /api/products/search?q=...
    public List<ProductDto> search(@RequestParam String q) { // q — текст пошуку
        return service.search(q); // повертаємо знайдені товари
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
