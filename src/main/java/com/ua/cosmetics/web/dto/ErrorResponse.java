package com.ua.cosmetics.web.dto;

import java.util.List;

/** Єдиний формат помилки для всього API. */
public record ErrorResponse(int status, String message, List<String> details) {

    public ErrorResponse(int status, String message) {
        this(status, message, List.of());
    }
}
