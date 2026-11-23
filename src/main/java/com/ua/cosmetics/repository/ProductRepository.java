package com.ua.cosmetics.repository; // пакет репозиторіїв

import com.ua.cosmetics.domain.Product; // сутність товару

import java.util.List; // список
import java.util.Optional; // контейнер «значення може бути відсутнє»

/** Сховище товарів. Сервіс знає лише цей інтерфейс. */
public interface ProductRepository { // інтерфейс сховища: сервіс знає лише його
    List<Product> findAll(); // усі товари

    Optional<Product> findById(Long id); // товар за id (може не бути)

    List<Product> findByCategory(String category); // товари однієї категорії

    Product save(Product product); // зберегти новий або оновити існуючий

    /** true — видалили, false — такого id не було. */
    boolean deleteById(Long id); // видалити; false, якщо такого id немає
}
