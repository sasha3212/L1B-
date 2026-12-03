package com.ua.cosmetics.web;

import com.ua.cosmetics.service.ProductService;
import com.ua.cosmetics.web.dto.PageDto;
import com.ua.cosmetics.web.dto.ProductDto;
import com.ua.cosmetics.web.dto.ProductRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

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
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDto> list(@RequestParam(required = false) String category) {
        return service.findAll(category);
    }

    @GetMapping("/page")
    public PageDto<ProductDto> page(@RequestParam(required = false) String category,
                                    @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return service.findPage(category, pageable);
    }

    @GetMapping("/cheap")
    public PageDto<ProductDto> cheap(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "5") int size) {
        return service.findCheap(page, size);
    }

    @GetMapping("/count")
    public Map<String, Object> count(@RequestParam String brand) {
        return Map.of("brand", brand, "count", service.countByBrand(brand));
    }

    @GetMapping("/search")
    public List<ProductDto> search(@RequestParam String q) {
        return service.search(q);
    }

    @GetMapping("/{id}")
    public ProductDto getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
