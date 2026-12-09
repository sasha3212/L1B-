package com.ua.cosmetics.domain; // пакет моделі

import lombok.AllArgsConstructor; // Lombok: конструктор з усіма полями
import lombok.Getter; // Lombok: геттери
import lombok.NoArgsConstructor; // Lombok: конструктор без аргументів
import lombok.Setter; // Lombok: сеттери
import org.springframework.data.annotation.Id; // ідентифікатор документа (_id)
import org.springframework.data.mongodb.core.mapping.Document; // клас зберігається в MongoDB

import java.time.Instant; // момент часу (дата і час у UTC)

/**
 * Відгук на товар. Зберігається в MongoDB, а не в PostgreSQL.
 * productId — звичайне число, а не зовнішній ключ: Mongo нічого не знає про таблицю products.
 */
@Document("reviews") // документи лежать у колекції reviews
@Getter // Lombok: геттери для всіх полів
@Setter // Lombok: сеттери для всіх полів
@NoArgsConstructor // Lombok: порожній конструктор (потрібен Spring Data)
@AllArgsConstructor // Lombok: конструктор з усіма полями
public class Review { // клас відгуку

    @Id // поле стає _id документа
    private String id; // id видає MongoDB (ObjectId у вигляді рядка)

    private Long productId; // id товару з PostgreSQL (не зовнішній ключ)
    private String author; // ім'я автора відгуку
    private int rating; // оцінка від 1 до 5
    private String text; // текст відгуку
    private Instant createdAt; // коли залишено відгук
}
