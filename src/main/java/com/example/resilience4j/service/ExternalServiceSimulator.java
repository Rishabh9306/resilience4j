package com.example.resilience4j.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * External Service Simulator that demonstrates various failure scenarios
 */
@Service
public class ExternalServiceSimulator {

    private static final Logger logger = LoggerFactory.getLogger(ExternalServiceSimulator.class);
    private final Random random = new Random();

    // Counter to track requests
    private int requestCounter = 0;

    /**
     * Simulates an external service call that may fail or be slow
     */
    public String callExternalService(String input) {
        requestCounter++;
        logger.info("Calling external service with input: {} (Request #{})", input, requestCounter);

        // Simulate random failures (30% chance)
        if (random.nextDouble() < 0.3) {
            logger.error("External service call failed for input: {}", input);
            throw new RuntimeException("External service is down!");
        }

        // Simulate random delays
        int delay = 100 + random.nextInt(1900); // 100ms to 2000ms
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Service call interrupted", e);
        }

        String response = "Response for '" + input + "' at " + LocalDateTime.now();
        logger.info("External service responded: {}", response);
        return response;
    }

    /**
     * Simulates a fast external service
     */
    public String callFastService(String input) {
        logger.info("Calling fast service with input: {}", input);
        return "Fast response for: " + input + " at " + LocalDateTime.now();
    }

    /**
     * Simulates a slow external service
     */
    public String callSlowService(String input) {
        logger.info("Calling slow service with input: {}", input);
        try {
            Thread.sleep(5000); // Always slow (5 seconds)
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Slow service call interrupted", e);
        }
        return "Slow response for: " + input + " at " + LocalDateTime.now();
    }

    /**
     * Simulates a service that always fails
     */
    public String callFailingService(String input) {
        logger.error("Calling failing service with input: {}", input);
        throw new RuntimeException("This service always fails!");
    }

    /**
     * Simulates payment processing
     */
    public String processPayment(String paymentId, double amount) {
        logger.info("Processing payment {} for amount: {}", paymentId, amount);
        
        // Simulate processing time
        try {
            Thread.sleep(200 + random.nextInt(300));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Payment processing interrupted", e);
        }

        // 20% failure rate for payments
        if (random.nextDouble() < 0.2) {
            logger.error("Payment processing failed for payment: {}", paymentId);
            throw new RuntimeException("Payment processing failed!");
        }

        return "Payment " + paymentId + " processed successfully for $" + amount;
    }

    public int getRequestCounter() {
        return requestCounter;
    }

    public void resetCounter() {
        requestCounter = 0;
    }
}
