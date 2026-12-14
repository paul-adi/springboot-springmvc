package com.zxcv.springbootspringmvc.module.resilience.service;

import com.zxcv.springbootspringmvc.module.httpinterface.client.MockServiceClient;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResilienceService {

    private final MockServiceClient mockServiceClient;

    @Retryable(
            // only retry temporary problems : connection error / timeout, and 5xx
            includes = {
                    ResourceAccessException.class,
                    HttpServerErrorException.class
            },
            maxRetries = 3, // 4 calls in total (1 first call + 3 retries)
            delay = 500, // 0.5 sec before the first retry
            multiplier = 2, // next delays are doubled : 0.5 -> 1 -> 2 sec
            jitter = 100, // randomly add / subtract up to 0.1 sec (also doubled each retry)
            maxDelay = 5000 // delay will never exceed 5 sec
    )
    public GetTestResponse retryTest() {
        log.info("Calling mock-service...");
        return mockServiceClient.getTest("John Doe", "Hello!");
    }

    @SneakyThrows
    @ConcurrencyLimit(2) // max 2 calls at the same time, the rest will wait
    public String concurrencyLimitTest(int no) {
        log.info("Request {} started", no);
        Thread.sleep(Duration.ofSeconds(2)); // simulate a slow call
        log.info("Request {} finished", no);
        return "Request " + no + " done";
    }

    // circuit breaker states :
    // - CLOSED : normal, all calls are allowed
    // - OPEN : server has a problem, new calls are rejected
    // - HALF_OPEN : allow some calls to check if the server has recovered
    @CircuitBreaker(name = "mock-service")
    public GetTestResponse circuitBreakerTest() {
        log.info("Calling mock-service...");
        return mockServiceClient.getTest("John Doe", "Hello!");
    }

}
