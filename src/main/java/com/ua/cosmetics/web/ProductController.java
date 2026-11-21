package com.ua.cosmetics.web; // пакет веб-шару

import com.ua.cosmetics.service.ProductService; // сервіс товарів
import com.ua.cosmetics.web.dto.ProductDto; // DTO товару для відповіді
import org.springframework.web.bind.annotation.GetMapping; // обробник GET
import org.springframework.web.bind.annotation.PathVariable; // значення зі шляху URL
import org.springframework.web.bind.annotation.RequestMapping; // спільний префікс шляху
import org.springframework.web.bind.annotation.RestController; // контролер, що повертає JSON

import java.util.List; // список

/**
 * GET /api/products      → усі товари
 * GET /api/products/{id} → один товар (404, якщо немає)
 */
@RestController // контролер, відповіді перетворюються на JSON
@RequestMapping("/api/products") // усі шляхи починаються з /api/products
public class ProductController { // контролер товарів

    private final ProductService service; // сервіс, з яким працює контролер

    public ProductController(ProductService service) { // Spring передає сервіс у конструктор
        this.service = service; // запам'ятовуємо сервіс
    }

    @GetMapping // GET /api/products
    public List<ProductDto> list() { // список товарів
        return service.findAll(); // повертаємо всі товари
    }

    @GetMapping("/{id}") // GET /api/products/{id}
    public ProductDto getOne(@PathVariable Long id) { // id береться зі шляху
        return service.findById(id); // повертаємо один товар
    }
}
