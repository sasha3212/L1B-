package com.ua.cosmetics.repository.mongo; // пакет Mongo-репозиторіїв

import com.ua.cosmetics.domain.Review; // документ відгуку
import org.springframework.data.mongodb.repository.MongoRepository; // готовий репозиторій Spring Data MongoDB

import java.util.List; // список

/** CRUD (save, findById, findAll, deleteById...) дає MongoRepository, реалізацію пише Spring. */
public interface ReviewRepository extends MongoRepository<Review, String> { // Review — документ, String — тип id

    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId); // похідний метод: {productId: ?}, найновіші першими

    void deleteByProductId(Long productId); // похідний метод: видалити всі відгуки товару
}
