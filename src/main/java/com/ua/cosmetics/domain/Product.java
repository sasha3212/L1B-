package com.ua.cosmetics.domain; // пакет моделі

import lombok.AllArgsConstructor; // Lombok: конструктор з усіма полями
import lombok.Getter; // Lombok: геттери
import lombok.NoArgsConstructor; // Lombok: конструктор без аргументів
import lombok.Setter; // Lombok: сеттери

import java.math.BigDecimal; // точне десяткове число для грошей

/** Товар магазину косметики. */
@Getter // Lombok: геттери для всіх полів
@Setter // Lombok: сеттери для всіх полів
@NoArgsConstructor // Lombok: порожній конструктор (потрібен JPA)
@AllArgsConstructor // Lombok: конструктор з усіма полями
public class Product { // клас товару
    private Long id; // унікальний номер товару
    private String name; // назва товару
    private String brand; // бренд
    private String category; // категорія
    private BigDecimal price; // ціна
    private String description; // опис
}
