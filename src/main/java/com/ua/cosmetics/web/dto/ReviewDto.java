package com.ua.cosmetics.web.dto; // пакет DTO

import com.ua.cosmetics.domain.Review; // документ відгуку

import java.time.Instant; // момент часу

/** Те, що API віддає клієнту про відгук. */
public record ReviewDto(String id, Long productId, String author, int rating, String text, Instant createdAt) { // поля відповіді

    public static ReviewDto from(Review r) { // перетворення Review → ReviewDto
        return new ReviewDto(r.getId(), r.getProductId(), r.getAuthor(), r.getRating(), r.getText(), r.getCreatedAt()); // копіюємо поля
    }
}
