package com.ua.cosmetics.exception; // пакет винятків

/** Товару з таким id немає → 404 (GlobalExceptionHandler). */
public class ProductNotFoundException extends RuntimeException { // виняток «товар не знайдено»
    public ProductNotFoundException(Long id) { // конструктор приймає id
        super("Товар з id=" + id + " не знайдено"); // текст помилки
    }
}
