package com.ua.cosmetics.repository.jpa;

import com.ua.cosmetics.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/** Spring Data сам пише реалізацію; запит findBy... будується з назви методу. */
public interface ProductJpaRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryIgnoreCaseOrderById(String category);

    /** Сторінка з фільтром; Spring додає ORDER BY, LIMIT, OFFSET з Pageable. */
    Page<Product> findByCategoryIgnoreCase(String category, Pageable pageable);

    /** Читаємо VIEW нативним SQL. */
    @Query(value = "SELECT * FROM products_cheap ORDER BY price, id",
           countQuery = "SELECT count(*) FROM products_cheap",
           nativeQuery = true)
    Page<Product> findCheap(Pageable pageable);

    /** Повнотекстовий пошук: усі слова мають збігтися, найрелевантніші — першими. */
    @Query(value = """
            SELECT * FROM products
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Product> search(String q);

    /** Викликаємо функцію БД. */
    @Query(value = "SELECT count_products_by_brand(:brand)", nativeQuery = true)
    long countByBrand(String brand);
}
