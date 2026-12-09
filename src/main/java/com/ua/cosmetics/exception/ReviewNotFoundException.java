package com.ua.cosmetics.exception; // пакет винятків

/** Відгуку з таким id немає → 404 (GlobalExceptionHandler). */
public class ReviewNotFoundException extends RuntimeException { // виняток «відгук не знайдено»
    public ReviewNotFoundException(String id) { // конструктор приймає id відгуку
        super("Відгук з id=" + id + " не знайдено"); // текст помилки
    }
}
