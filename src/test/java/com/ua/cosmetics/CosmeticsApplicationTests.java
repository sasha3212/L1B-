package com.ua.cosmetics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class CosmeticsApplicationTests {

    @Test
    void contextLoads() {
    }
}
