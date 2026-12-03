package com.ua.cosmetics.repository.jpa; // пакет JPA-репозиторіїв

import com.ua.cosmetics.domain.Product; // сутність товару
import org.springframework.data.domain.Page; // сторінка результатів
import org.springframework.data.domain.Pageable; // параметри сторінки: номер, розмір, сортування
import org.springframework.data.jpa.repository.JpaRepository; // готовий репозиторій Spring Data
import org.springframework.data.jpa.repository.Query; // свій запит до бази

import java.util.List; // список

/** Spring Data сам пише реалізацію; запит findBy... будується з назви методу. */
public interface ProductJpaRepository extends JpaRepository<Product, Long> { // Spring Data пише реалізацію сам; Product — сутність, Long — тип id

    List<Product> findByCategoryIgnoreCaseOrderById(String category); // WHERE lower(category) = lower(?) ORDER BY id

    /** Сторінка з фільтром; Spring додає ORDER BY, LIMIT, OFFSET з Pageable. */
    Page<Product> findByCategoryIgnoreCase(String category, Pageable pageable); // те саме, але сторінкою

    /** Читаємо VIEW нативним SQL. */
    @Query(value = "SELECT * FROM products_cheap ORDER BY price, id", // нативний SQL до VIEW
           countQuery = "SELECT count(*) FROM products_cheap", // окремий запит для кількості
           nativeQuery = true) // SQL бази, а не JPQL
    Page<Product> findCheap(Pageable pageable); // сторінка дешевих товарів

    /** Повнотекстовий пошук: усі слова мають збігтися, найрелевантніші — першими. */
    @Query(value = """
            SELECT * FROM products
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true) // нативний SQL
    List<Product> search(String q); // пошук за текстом

    /** Викликаємо функцію БД. */
    @Query(value = "SELECT count_products_by_brand(:brand)", nativeQuery = true) // викликаємо функцію БД
    long countByBrand(String brand); // кількість товарів бренду
}
