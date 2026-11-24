package com.ua.cosmetics.exception;

/** Товару з таким id немає → 404 (GlobalExceptionHandler). */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super("Товар з id=" + id + " не знайдено");
    }
}
