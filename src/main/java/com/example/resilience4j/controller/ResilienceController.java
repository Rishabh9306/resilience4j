package com.example.resilience4j.controller;

import com.example.resilience4j.service.ResilientService;
import com.example.resilience4j.service.ExternalServiceSimulator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller demonstrating Resilience4j patterns
 */
@RestController
@RequestMapping("/api/resilience")
public class ResilienceController {

    private static final Logger logger = LoggerFactory.getLogger(ResilienceController.class);

    @Autowired
    private ResilientService resilientService;

    @Autowired
    private ExternalServiceSimulator externalServiceSimulator;

    // ===== INDIVIDUAL PATTERN ENDPOINTS =====

    @GetMapping("/circuit-breaker")
    public ResponseEntity<String> testCircuitBreaker(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Circuit Breaker pattern");
        try {
            String result = resilientService.callWithCircuitBreaker(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Circuit Breaker Error: " + e.getMessage());
        }
    }

    @GetMapping("/retry")
    public ResponseEntity<String> testRetry(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Retry pattern");
        try {
            String result = resilientService.callWithRetry(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Retry Error: " + e.getMessage());
        }
    }

    @GetMapping("/rate-limiter")
    public ResponseEntity<String> testRateLimit(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Rate Limiter pattern");
        try {
            String result = resilientService.callWithRateLimit(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(429).body("Rate Limit Error: " + e.getMessage());
        }
    }

    @GetMapping("/bulkhead")
    public ResponseEntity<String> testBulkhead(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Bulkhead pattern");
        try {
            String result = resilientService.callWithBulkhead(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(503).body("Bulkhead Error: " + e.getMessage());
        }
    }

    @GetMapping("/time-limiter")
    public ResponseEntity<CompletableFuture<String>> testTimeLimit(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Time Limiter pattern");
        try {
            CompletableFuture<String> result = resilientService.callWithTimeLimit(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            CompletableFuture<String> errorResult = CompletableFuture.completedFuture("Time Limit Error: " + e.getMessage());
            return ResponseEntity.status(408).body(errorResult);
        }
    }

    @GetMapping("/cache")
    public ResponseEntity<String> testCache(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Cache pattern");
        try {
            String result = resilientService.callWithCache(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Cache Error: " + e.getMessage());
        }
    }

    // ===== COMBINED PATTERNS =====

    @GetMapping("/combined")
    public ResponseEntity<String> testCombinedPatterns(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Combined patterns (Circuit Breaker + Retry + Rate Limiter + Bulkhead)");
        try {
            String result = resilientService.callWithCombinedPatterns(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Combined Patterns Error: " + e.getMessage());
        }
    }

    @PostMapping("/payment")
    public ResponseEntity<String> processPayment(
            @RequestParam String paymentId,
            @RequestParam double amount) {
        logger.info("Processing payment with resilience patterns");
        try {
            String result = resilientService.processPaymentWithResilience(paymentId, amount);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Payment Error: " + e.getMessage());
        }
    }

    @GetMapping("/threadpool-bulkhead")
    public ResponseEntity<CompletableFuture<String>> testThreadPoolBulkhead(@RequestParam(defaultValue = "test") String input) {
        logger.info("Testing Thread Pool Bulkhead pattern");
        try {
            CompletableFuture<String> result = resilientService.callWithThreadPoolBulkhead(input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            CompletableFuture<String> errorResult = CompletableFuture.completedFuture("Thread Pool Bulkhead Error: " + e.getMessage());
            return ResponseEntity.status(503).body(errorResult);
        }
    }

    // ===== UTILITY ENDPOINTS =====

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "Resilience4j Demo");
        status.put("status", "running");
        status.put("requestCount", externalServiceSimulator.getRequestCounter());
        status.put("availablePatterns", new String[]{
            "circuit-breaker", "retry", "rate-limiter", "bulkhead", 
            "time-limiter", "cache", "combined", "threadpool-bulkhead"
        });
        return ResponseEntity.ok(status);
    }

    @PostMapping("/reset")
    public ResponseEntity<String> resetCounters() {
        externalServiceSimulator.resetCounter();
        return ResponseEntity.ok("Counters reset successfully");
    }

    // ===== LOAD TESTING HELPERS =====

    @GetMapping("/load-test/circuit-breaker")
    public ResponseEntity<Map<String, Object>> loadTestCircuitBreaker(@RequestParam(defaultValue = "10") int requests) {
        logger.info("Load testing Circuit Breaker with {} requests", requests);
        
        Map<String, Object> results = new HashMap<>();
        int successCount = 0;
        int errorCount = 0;
        
        for (int i = 0; i < requests; i++) {
            try {
                resilientService.callWithCircuitBreaker("load-test-" + i);
                successCount++;
            } catch (Exception e) {
                errorCount++;
            }
        }
        
        results.put("totalRequests", requests);
        results.put("successCount", successCount);
        results.put("errorCount", errorCount);
        results.put("successRate", (double) successCount / requests * 100);
        
        return ResponseEntity.ok(results);
    }

    @GetMapping("/load-test/rate-limiter")
    public ResponseEntity<Map<String, Object>> loadTestRateLimit(@RequestParam(defaultValue = "20") int requests) {
        logger.info("Load testing Rate Limiter with {} requests", requests);
        
        Map<String, Object> results = new HashMap<>();
        int successCount = 0;
        int rateLimitedCount = 0;
        
        for (int i = 0; i < requests; i++) {
            try {
                resilientService.callWithRateLimit("load-test-" + i);
                successCount++;
            } catch (Exception e) {
                rateLimitedCount++;
            }
        }
        
        results.put("totalRequests", requests);
        results.put("successCount", successCount);
        results.put("rateLimitedCount", rateLimitedCount);
        results.put("allowedRate", (double) successCount / requests * 100);
        
        return ResponseEntity.ok(results);
    }
}
