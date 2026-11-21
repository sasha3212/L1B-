package com.ua.cosmetics; // пакет застосунку

import org.springframework.boot.SpringApplication; // клас, що запускає Spring Boot
import org.springframework.boot.autoconfigure.SpringBootApplication; // головна анотація Spring Boot

@SpringBootApplication // головна анотація: конфігурація + автоналаштування + пошук бінів
public class CosmeticsApplication { // головний клас застосунку

    public static void main(String[] args) { // точка входу програми
        SpringApplication.run(CosmeticsApplication.class, args); // запускаємо Spring Boot
    }
}
