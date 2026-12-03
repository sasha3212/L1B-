package com.ua.cosmetics.service;

import com.ua.cosmetics.domain.Product;
import com.ua.cosmetics.exception.ProductNotFoundException;
import com.ua.cosmetics.repository.ProductRepository;
import com.ua.cosmetics.web.dto.PageDto;
import com.ua.cosmetics.web.dto.ProductDto;
import com.ua.cosmetics.web.dto.ProductRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Бізнес-логіка товарів. */
@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductDto> findAll(String category) {
        List<Product> products = (category == null || category.isBlank())
                ? repository.findAll()
                : repository.findByCategory(category);
        return products.stream().map(ProductDto::from).toList();
    }

    public PageDto<ProductDto> findPage(String category, Pageable pageable) {
        return PageDto.from(repository.findPage(category, pageable).map(ProductDto::from));
    }

    public PageDto<ProductDto> findCheap(int page, int size) {
        return PageDto.from(repository.findCheap(PageRequest.of(page, size)).map(ProductDto::from));
    }

    public long countByBrand(String brand) {
        return repository.countByBrand(brand);
    }

    public List<ProductDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.search(query.trim()).stream().map(ProductDto::from).toList();
    }

    public ProductDto findById(Long id) {
        return repository.findById(id)
                .map(ProductDto::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductDto create(ProductRequest request) {
        return ProductDto.from(repository.save(request.toProduct(null)));
    }

    public ProductDto update(Long id, ProductRequest request) {
        findById(id); // 404, якщо немає
        return ProductDto.from(repository.save(request.toProduct(id)));
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new ProductNotFoundException(id);
        }
    }
}
