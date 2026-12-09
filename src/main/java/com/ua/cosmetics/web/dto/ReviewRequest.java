package com.ua.cosmetics.web.dto; // пакет DTO

import jakarta.validation.constraints.Max; // максимальне значення числа
import jakarta.validation.constraints.Min; // мінімальне значення числа
import jakarta.validation.constraints.NotBlank; // рядок не порожній

/** Тіло POST /api/products/{id}/reviews. */
public record ReviewRequest( // дані нового відгуку
        @NotBlank(message = "автор обов'язковий") String author, // автор не може бути порожнім
        @Min(value = 1, message = "оцінка від 1 до 5") // оцінка не менша за 1
        @Max(value = 5, message = "оцінка від 1 до 5") int rating, // і не більша за 5
        @NotBlank(message = "текст обов'язковий") String text) { // текст не може бути порожнім
}
