package com.ua.cosmetics.exception; // пакет винятків

import org.springframework.http.HttpStatus; // HTTP-статуси (200, 404...)
import org.springframework.web.bind.annotation.ResponseStatus; // задає HTTP-статус відповіді

/** Товару з таким id немає → 404. */
@ResponseStatus(HttpStatus.NOT_FOUND) // Spring поверне 404, якщо цей виняток не оброблено
public class ProductNotFoundException extends RuntimeException { // виняток «товар не знайдено»
    public ProductNotFoundException(Long id) { // конструктор приймає id
        super("Товар з id=" + id + " не знайдено"); // текст помилки
    }
}
