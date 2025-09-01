package com.example.resilience4j.service;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Service class demonstrating all Resilience4j patterns
 */
@Service
public class ResilientService {

    private static final Logger logger = LoggerFactory.getLogger(ResilientService.class);

    @Autowired
    private ExternalServiceSimulator externalServiceSimulator;

    // ===== CIRCUIT BREAKER PATTERN =====

    @CircuitBreaker(name = "externalService", fallbackMethod = "fallbackResponse")
    public String callWithCircuitBreaker(String input) {
        logger.info("Calling external service with Circuit Breaker protection");
        return externalServiceSimulator.callExternalService(input);
    }

    // ===== RETRY PATTERN =====

    @Retry(name = "externalService", fallbackMethod = "fallbackResponse")
    public String callWithRetry(String input) {
        logger.info("Calling external service with Retry pattern");
        return externalServiceSimulator.callExternalService(input);
    }

    // ===== RATE LIMITER PATTERN =====

    @RateLimiter(name = "externalService", fallbackMethod = "rateLimitFallback")
    public String callWithRateLimit(String input) {
        logger.info("Calling external service with Rate Limiter");
        return externalServiceSimulator.callFastService(input);
    }

    // ===== BULKHEAD PATTERN =====

    @Bulkhead(name = "externalService", fallbackMethod = "fallbackResponse")
    public String callWithBulkhead(String input) {
        logger.info("Calling external service with Bulkhead pattern");
        return externalServiceSimulator.callExternalService(input);
    }

    // ===== TIME LIMITER PATTERN =====

    @TimeLimiter(name = "externalService", fallbackMethod = "timeoutFallback")
    public CompletableFuture<String> callWithTimeLimit(String input) {
        logger.info("Calling external service with Time Limiter");
        return CompletableFuture.supplyAsync(() -> 
            externalServiceSimulator.callSlowService(input)
        );
    }

    // ===== CACHE PATTERN =====

    @Cacheable(value = "externalServiceCache")
    public String callWithCache(String input) {
        logger.info("Calling external service with Cache (this should be cached after first call)");
        return externalServiceSimulator.callFastService(input);
    }

    // ===== COMBINED PATTERNS =====

    @CircuitBreaker(name = "externalService", fallbackMethod = "fallbackResponse")
    @Retry(name = "externalService")
    @RateLimiter(name = "externalService")
    @Bulkhead(name = "externalService")
    public String callWithCombinedPatterns(String input) {
        logger.info("Calling external service with combined Circuit Breaker + Retry + Rate Limiter + Bulkhead");
        return externalServiceSimulator.callExternalService(input);
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
    @Retry(name = "paymentService")
    @RateLimiter(name = "paymentService")
    @Bulkhead(name = "paymentService")
    public String processPaymentWithResilience(String paymentId, double amount) {
        logger.info("Processing payment with all resilience patterns");
        return externalServiceSimulator.processPayment(paymentId, amount);
    }

    // ===== THREAD POOL BULKHEAD =====

    @Bulkhead(name = "externalService", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "asyncFallback")
    public CompletableFuture<String> callWithThreadPoolBulkhead(String input) {
        logger.info("Calling external service with Thread Pool Bulkhead");
        return CompletableFuture.supplyAsync(() -> 
            externalServiceSimulator.callExternalService(input)
        );
    }

    // ===== FALLBACK METHODS =====

    public String fallbackResponse(String input, Exception ex) {
        logger.warn("Fallback triggered for input: '{}' due to: {}", input, ex.getMessage());
        return "Fallback response for: " + input + " (Error: " + ex.getMessage() + ")";
    }

    public String rateLimitFallback(String input, Exception ex) {
        logger.warn("Rate limit fallback triggered for input: '{}'", input);
        return "Rate limit exceeded for: " + input + ". Please try again later.";
    }

    public CompletableFuture<String> timeoutFallback(String input, Exception ex) {
        logger.warn("Timeout fallback triggered for input: '{}'", input);
        return CompletableFuture.completedFuture("Timeout fallback for: " + input + " (Request timed out)");
    }

    public String paymentFallback(String paymentId, double amount, Exception ex) {
        logger.warn("Payment fallback triggered for payment: '{}', amount: {}", paymentId, amount);
        return "Payment " + paymentId + " failed but queued for retry. Amount: $" + amount;
    }

    public CompletableFuture<String> asyncFallback(String input, Exception ex) {
        logger.warn("Async fallback triggered for input: '{}'", input);
        return CompletableFuture.completedFuture("Async fallback for: " + input + " (Bulkhead full)");
    }
}
