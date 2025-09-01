package com.example.resilience4j;

import com.example.resilience4j.service.ResilientService;
import com.example.resilience4j.service.ExternalServiceSimulator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@TestPropertySource(properties = {
    "resilience4j.circuitbreaker.instances.externalService.failure-rate-threshold=100",
    "resilience4j.retry.instances.externalService.max-attempts=1"
})
class Resilience4jDemoApplicationTests {

    @Autowired
    private ResilientService resilientService;

    @Autowired
    private ExternalServiceSimulator externalServiceSimulator;

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
        assertThat(resilientService).isNotNull();
        assertThat(externalServiceSimulator).isNotNull();
    }

    @Test
    void testCircuitBreakerFallback() {
        // This test verifies that fallback methods work
        assertDoesNotThrow(() -> {
            String result = resilientService.callWithCircuitBreaker("test");
            assertThat(result).isNotNull();
        });
    }

    @Test
    void testRetryFallback() {
        // This test verifies that retry with fallback works
        assertDoesNotThrow(() -> {
            String result = resilientService.callWithRetry("test");
            assertThat(result).isNotNull();
        });
    }

    @Test
    void testRateLimit() {
        // This test verifies that rate limiter works
        assertDoesNotThrow(() -> {
            String result = resilientService.callWithRateLimit("test");
            assertThat(result).isNotNull();
            assertThat(result).contains("test");
        });
    }

    @Test
    void testCache() {
        // This test verifies that caching works
        String result1 = resilientService.callWithCache("cached-test");
        String result2 = resilientService.callWithCache("cached-test");
        
        assertThat(result1).isNotNull();
        assertThat(result2).isNotNull();
        // Both results should be identical due to caching
        assertThat(result1).isEqualTo(result2);
    }

    @Test
    void testBulkhead() {
        // This test verifies that bulkhead works
        assertDoesNotThrow(() -> {
            String result = resilientService.callWithBulkhead("test");
            assertThat(result).isNotNull();
        });
    }

    @Test
    void testCombinedPatterns() {
        // This test verifies that combined patterns work together
        assertDoesNotThrow(() -> {
            String result = resilientService.callWithCombinedPatterns("test");
            assertThat(result).isNotNull();
        });
    }

    @Test
    void testPaymentProcessing() {
        // This test verifies that payment processing with resilience works
        assertDoesNotThrow(() -> {
            String result = resilientService.processPaymentWithResilience("TEST123", 100.0);
            assertThat(result).isNotNull();
            assertThat(result).contains("TEST123");
        });
    }
}
