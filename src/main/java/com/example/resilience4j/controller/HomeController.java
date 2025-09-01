package com.example.resilience4j.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

/**
 * Home controller providing API documentation and demo information
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> welcome = new HashMap<>();
        welcome.put("service", "Resilience4j Demo Application");
        welcome.put("description", "Comprehensive demonstration of all Resilience4j patterns");
        welcome.put("version", "1.0.0");
        
        Map<String, Object> patterns = new HashMap<>();
        patterns.put("circuit-breaker", "Prevents cascade failures by failing fast when error threshold reached");
        patterns.put("retry", "Automatically retries failed operations with configurable backoff");
        patterns.put("rate-limiter", "Controls the rate of incoming requests");
        patterns.put("bulkhead", "Isolates resources to prevent one failing component from affecting others");
        patterns.put("time-limiter", "Sets timeouts for operations to prevent hanging");
        patterns.put("cache", "Caches successful responses to improve performance");
        
        welcome.put("available-patterns", patterns);
        
        Map<String, Object> endpoints = new HashMap<>();
        endpoints.put("pattern-demos", "/api/resilience/");
        endpoints.put("monitoring", "/api/monitoring/");
        endpoints.put("health", "/actuator/health");
        endpoints.put("metrics", "/actuator/metrics");
        endpoints.put("circuit-breakers", "/actuator/circuitbreakers");
        
        welcome.put("endpoints", endpoints);
        
        Map<String, String> examples = new HashMap<>();
        examples.put("Test Circuit Breaker", "GET /api/resilience/circuit-breaker?input=test");
        examples.put("Test Retry", "GET /api/resilience/retry?input=test");
        examples.put("Test Rate Limiter", "GET /api/resilience/rate-limiter?input=test");
        examples.put("Test Combined Patterns", "GET /api/resilience/combined?input=test");
        examples.put("Process Payment", "POST /api/resilience/payment?paymentId=PAY123&amount=100.0");
        examples.put("Load Test Circuit Breaker", "GET /api/resilience/load-test/circuit-breaker?requests=10");
        examples.put("Monitor Circuit Breakers", "GET /api/monitoring/circuit-breakers");
        examples.put("Health Overview", "GET /api/monitoring/health-summary");
        
        welcome.put("example-calls", examples);
        
        welcome.put("notes", Arrays.asList(
            "Each pattern can be tested individually or in combination",
            "Monitor the health endpoints to see real-time status",
            "Use load test endpoints to see patterns in action",
            "Check /actuator/health for detailed Spring Boot health information",
            "The external service simulator has a 30% failure rate by design"
        ));
        
        return ResponseEntity.ok(welcome);
    }

    @GetMapping("/api")
    public ResponseEntity<Map<String, Object>> apiDocumentation() {
        Map<String, Object> api = new HashMap<>();
        
        Map<String, Object> resilience = new HashMap<>();
        resilience.put("circuit-breaker", "GET /api/resilience/circuit-breaker?input={text}");
        resilience.put("retry", "GET /api/resilience/retry?input={text}");
        resilience.put("rate-limiter", "GET /api/resilience/rate-limiter?input={text}");
        resilience.put("bulkhead", "GET /api/resilience/bulkhead?input={text}");
        resilience.put("time-limiter", "GET /api/resilience/time-limiter?input={text}");
        resilience.put("cache", "GET /api/resilience/cache?input={text}");
        resilience.put("combined", "GET /api/resilience/combined?input={text}");
        resilience.put("threadpool-bulkhead", "GET /api/resilience/threadpool-bulkhead?input={text}");
        resilience.put("payment", "POST /api/resilience/payment?paymentId={id}&amount={amount}");
        resilience.put("status", "GET /api/resilience/status");
        resilience.put("reset", "POST /api/resilience/reset");
        
        api.put("resilience-patterns", resilience);
        
        Map<String, Object> monitoring = new HashMap<>();
        monitoring.put("circuit-breakers", "GET /api/monitoring/circuit-breakers");
        monitoring.put("rate-limiters", "GET /api/monitoring/rate-limiters");
        monitoring.put("bulkheads", "GET /api/monitoring/bulkheads");
        monitoring.put("retries", "GET /api/monitoring/retries");
        monitoring.put("time-limiters", "GET /api/monitoring/time-limiters");
        monitoring.put("overview", "GET /api/monitoring/overview");
        monitoring.put("health-summary", "GET /api/monitoring/health-summary");
        monitoring.put("reset-metrics", "POST /api/monitoring/reset-metrics");
        
        api.put("monitoring", monitoring);
        
        Map<String, Object> loadTesting = new HashMap<>();
        loadTesting.put("circuit-breaker", "GET /api/resilience/load-test/circuit-breaker?requests={count}");
        loadTesting.put("rate-limiter", "GET /api/resilience/load-test/rate-limiter?requests={count}");
        
        api.put("load-testing", loadTesting);
        
        return ResponseEntity.ok(api);
    }
}
