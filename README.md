# resilience4j

A comprehensive Spring Boot application demonstrating all features of the Resilience4j library for building fault-tolerant, resilient systems.

## Resilience4j Patterns

Circuit Breaker - Prevents cascade failures
Retry - Automatic retry with exponential backoff
Rate Limiter - Controls request frequency
Bulkhead - Resource isolation
Time Limiter - Timeout handling
Cache - Response caching with Spring Cache

## Application URLs

Application is running at: http://localhost:8080
API Documentation: http://localhost:8080/api
Health Check: http://localhost:8080/actuator/health
Circuit Breaker Status: http://localhost:8080/api/monitoring/circuit-breakers

## Test Commands

```bash
# Test Circuit Breaker
curl "http://localhost:8080/api/resilience/circuit-breaker?input=test"

# Test Rate Limiter (make rapid calls)
for i in {1..15}; do curl "http://localhost:8080/api/resilience/rate-limiter?input=test$i"; done

# Test Combined Patterns
curl "http://localhost:8080/api/resilience/combined?input=test"

# Load Test Circuit Breaker
curl "http://localhost:8080/api/resilience/load-test/circuit-breaker?requests=20"

# Monitor Circuit Breaker Status
curl "http://localhost:8080/api/monitoring/circuit-breakers"
```

## Getting Started

1. Clone the repository
2. Run `mvn spring-boot:run`
3. Access the application at http://localhost:8080
4. Use the test commands above to see resilience patterns in action
