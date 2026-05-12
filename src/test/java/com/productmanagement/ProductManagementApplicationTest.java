package com.productmanagement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test: verifies the Spring application context loads without errors.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Application Context Load Test")
class ProductManagementApplicationTest {

    @Test
    @DisplayName("Spring context loads successfully")
    void contextLoads() {
        // If no exception is thrown, the context loaded successfully
    }
}
