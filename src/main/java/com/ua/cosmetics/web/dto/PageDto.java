package com.ua.cosmetics.web.dto; // пакет DTO

import org.springframework.data.domain.Page; // сторінка результатів

import java.util.List; // список

/** Одна сторінка результату. */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) { // сторінка: дані, номер, розмір, усього елементів, усього сторінок

    public static <T> PageDto<T> from(Page<T> p) { // перетворення Page → PageDto
        return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages()); // копіюємо потрібні поля
    }
}
