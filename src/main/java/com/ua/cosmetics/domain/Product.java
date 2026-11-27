package com.ua.cosmetics.domain; // пакет моделі

import jakarta.persistence.Column; // налаштування колонки таблиці
import jakarta.persistence.Entity; // позначає клас як сутність JPA
import jakarta.persistence.GeneratedValue; // id генерується автоматично
import jakarta.persistence.GenerationType; // спосіб генерації id
import jakarta.persistence.Id; // первинний ключ
import jakarta.persistence.Table; // назва таблиці в базі
import lombok.AllArgsConstructor; // Lombok: конструктор з усіма полями
import lombok.Getter; // Lombok: геттери
import lombok.NoArgsConstructor; // Lombok: конструктор без аргументів
import lombok.Setter; // Lombok: сеттери

import java.math.BigDecimal; // точне десяткове число для грошей

/** Товар магазину косметики. JPA-сутність, таблиця products. */
@Entity // це сутність JPA, зберігається в базі
@Table(name = "products") // таблиця products
@Getter // Lombok: геттери для всіх полів
@Setter // Lombok: сеттери для всіх полів
@NoArgsConstructor // Lombok: порожній конструктор (потрібен JPA)
@AllArgsConstructor // Lombok: конструктор з усіма полями
public class Product { // клас товару
    @Id // первинний ключ
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id видає база (автоінкремент)
    private Long id; // унікальний номер товару

    @Column(nullable = false) // колонка обов'язкова (NOT NULL)
    private String name; // назва товару

    @Column(nullable = false) // колонка обов'язкова (NOT NULL)
    private String brand; // бренд

    @Column(nullable = false) // колонка обов'язкова (NOT NULL)
    private String category; // категорія

    @Column(nullable = false, precision = 10, scale = 2) // ціна: до 10 цифр, 2 після коми
    private BigDecimal price; // ціна

    @Column(length = 1000) // опис до 1000 символів
    private String description; // опис
}
