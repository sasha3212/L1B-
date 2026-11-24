package com.ua.cosmetics.web.dto; // пакет DTO

import java.util.List; // список

/** Єдиний формат помилки для всього API. */
public record ErrorResponse(int status, String message, List<String> details) { // формат помилки: статус, повідомлення, деталі

    public ErrorResponse(int status, String message) { // скорочений конструктор без деталей
        this(status, message, List.of()); // деталі — порожній список
    }
}
