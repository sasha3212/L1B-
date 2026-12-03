package com.ua.cosmetics.repository.jpa;

import com.ua.cosmetics.domain.Product;
import com.ua.cosmetics.repository.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Наш ProductRepository поверх PostgreSQL. Сервіс і контролер не змінились —
 * вони залежать від інтерфейсу, а не від реалізації (DIP).
 */
@Repository
@Primary
public class JpaProductRepository implements ProductRepository {

    private final ProductJpaRepository jpa;

    public JpaProductRepository(ProductJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Product> findAll() {
        return jpa.findAll(Sort.by("id"));
    }

    @Override
    public List<Product> findByCategory(String category) {
        return jpa.findByCategoryIgnoreCaseOrderById(category);
    }

    @Override
    public Page<Product> findPage(String category, Pageable pageable) {
        return (category == null || category.isBlank())
                ? jpa.findAll(pageable)
                : jpa.findByCategoryIgnoreCase(category, pageable);
    }

    @Override
    public Page<Product> findCheap(Pageable pageable) {
        return jpa.findCheap(pageable);
    }

    @Override
    public long countByBrand(String brand) {
        return jpa.countByBrand(brand);
    }

    @Override
    public List<Product> search(String query) {
        return jpa.search(query);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Product save(Product product) {
        return jpa.save(product);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
