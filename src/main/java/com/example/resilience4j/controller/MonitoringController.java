package com.example.resilience4j.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for monitoring Resilience4j components
 */
@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    private RetryRegistry retryRegistry;

    @Autowired
    private RateLimiterRegistry rateLimiterRegistry;

    @Autowired
    private BulkheadRegistry bulkheadRegistry;

    @Autowired
    private TimeLimiterRegistry timeLimiterRegistry;

    @GetMapping("/circuit-breakers")
    public ResponseEntity<Map<String, Object>> getCircuitBreakersStatus() {
        Map<String, Object> status = new HashMap<>();
        
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(circuitBreaker -> {
            Map<String, Object> cbStatus = new HashMap<>();
            cbStatus.put("state", circuitBreaker.getState().toString());
            cbStatus.put("failureRate", circuitBreaker.getMetrics().getFailureRate());
            cbStatus.put("numberOfBufferedCalls", circuitBreaker.getMetrics().getNumberOfBufferedCalls());
            cbStatus.put("numberOfFailedCalls", circuitBreaker.getMetrics().getNumberOfFailedCalls());
            cbStatus.put("numberOfSuccessfulCalls", circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
            cbStatus.put("numberOfNotPermittedCalls", circuitBreaker.getMetrics().getNumberOfNotPermittedCalls());
            status.put(circuitBreaker.getName(), cbStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/rate-limiters")
    public ResponseEntity<Map<String, Object>> getRateLimitersStatus() {
        Map<String, Object> status = new HashMap<>();
        
        rateLimiterRegistry.getAllRateLimiters().forEach(rateLimiter -> {
            Map<String, Object> rlStatus = new HashMap<>();
            rlStatus.put("availablePermissions", rateLimiter.getMetrics().getAvailablePermissions());
            rlStatus.put("numberOfWaitingThreads", rateLimiter.getMetrics().getNumberOfWaitingThreads());
            status.put(rateLimiter.getName(), rlStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/bulkheads")
    public ResponseEntity<Map<String, Object>> getBulkheadsStatus() {
        Map<String, Object> status = new HashMap<>();
        
        bulkheadRegistry.getAllBulkheads().forEach(bulkhead -> {
            Map<String, Object> bhStatus = new HashMap<>();
            bhStatus.put("availableConcurrentCalls", bulkhead.getMetrics().getAvailableConcurrentCalls());
            bhStatus.put("maxAllowedConcurrentCalls", bulkhead.getMetrics().getMaxAllowedConcurrentCalls());
            status.put(bulkhead.getName(), bhStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/retries")
    public ResponseEntity<Map<String, Object>> getRetriesStatus() {
        Map<String, Object> status = new HashMap<>();
        
        retryRegistry.getAllRetries().forEach(retry -> {
            Map<String, Object> retryStatus = new HashMap<>();
            retryStatus.put("numberOfSuccessfulCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithoutRetryAttempt());
            retryStatus.put("numberOfSuccessfulCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt());
            retryStatus.put("numberOfFailedCallsWithoutRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithoutRetryAttempt());
            retryStatus.put("numberOfFailedCallsWithRetryAttempt", 
                retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
            status.put(retry.getName(), retryStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/time-limiters")
    public ResponseEntity<Map<String, Object>> getTimeLimitersStatus() {
        Map<String, Object> status = new HashMap<>();
        
        timeLimiterRegistry.getAllTimeLimiters().forEach(timeLimiter -> {
            Map<String, Object> tlStatus = new HashMap<>();
            tlStatus.put("name", timeLimiter.getName());
            tlStatus.put("config", "timeout configured");
            status.put(timeLimiter.getName(), tlStatus);
        });
        
        return ResponseEntity.ok(status);
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // Circuit Breakers Summary
        Map<String, String> cbSummary = new HashMap<>();
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> 
            cbSummary.put(cb.getName(), cb.getState().toString()));
        overview.put("circuitBreakers", cbSummary);
        
        // Rate Limiters Summary
        Map<String, Integer> rlSummary = new HashMap<>();
        rateLimiterRegistry.getAllRateLimiters().forEach(rl -> 
            rlSummary.put(rl.getName(), rl.getMetrics().getAvailablePermissions()));
        overview.put("rateLimiters", rlSummary);
        
        // Bulkheads Summary
        Map<String, Integer> bhSummary = new HashMap<>();
        bulkheadRegistry.getAllBulkheads().forEach(bh -> 
            bhSummary.put(bh.getName(), bh.getMetrics().getAvailableConcurrentCalls()));
        overview.put("bulkheads", bhSummary);
        
        return ResponseEntity.ok(overview);
    }

    @PostMapping("/reset-metrics")
    public ResponseEntity<String> resetMetrics() {
        // Reset circuit breaker metrics
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
            cb.reset();
        });
        
        return ResponseEntity.ok("All metrics have been reset");
    }

    @GetMapping("/health-summary")
    public ResponseEntity<Map<String, Object>> getHealthSummary() {
        Map<String, Object> health = new HashMap<>();
        
        // Check if any circuit breakers are open
        long openCircuitBreakers = circuitBreakerRegistry.getAllCircuitBreakers()
            .stream()
            .filter(cb -> cb.getState().toString().equals("OPEN"))
            .count();
        
        // Check rate limiter availability
        int totalRateLimiterPermissions = rateLimiterRegistry.getAllRateLimiters()
            .stream()
            .mapToInt(rl -> rl.getMetrics().getAvailablePermissions())
            .sum();
        
        // Check bulkhead availability
        int totalBulkheadCapacity = bulkheadRegistry.getAllBulkheads()
            .stream()
            .mapToInt(bh -> bh.getMetrics().getAvailableConcurrentCalls())
            .sum();
        
        health.put("overallStatus", openCircuitBreakers == 0 ? "HEALTHY" : "DEGRADED");
        health.put("openCircuitBreakers", openCircuitBreakers);
        health.put("totalRateLimiterPermissions", totalRateLimiterPermissions);
        health.put("totalBulkheadCapacity", totalBulkheadCapacity);
        health.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(health);
    }
}
