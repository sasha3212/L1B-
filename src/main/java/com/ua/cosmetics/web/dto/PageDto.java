package com.ua.cosmetics.web.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Одна сторінка результату. */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageDto<T> from(Page<T> p) {
        return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
