package com.zxcv.springbootspringmvc.module.resilience.web;

import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import com.zxcv.springbootspringmvc.module.resilience.service.ResilienceService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@RestController
@RequestMapping("/resilience")
@RequiredArgsConstructor
public class ResilienceController {

    private final ResilienceService resilienceService;

    @GetMapping("/retry-test")
    public GetTestResponse retryTest() {
        try {
            return resilienceService.retryTest();
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            log.warn("service is unavailable, using default value. Exception summary : {}", ExceptionLogUtils.summarize(ex));
            return new GetTestResponse("Fallback", "Guest", "Default message");// fallback
        }
    }

    @GetMapping("/concurrency-limit-test")
    public String concurrencyLimitTest(@RequestParam int no) {
        return resilienceService.concurrencyLimitTest(no);
    }

    @GetMapping("/circuit-breaker-test")
    public GetTestResponse circuitBreakerTest() {
        try {
            return resilienceService.circuitBreakerTest();
        } catch (CallNotPermittedException _) {
            log.warn("circuit breaker is open, service is not called");
            return new GetTestResponse("Circuit open", "Guest", "Default message");
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            log.warn("service is unavailable, using default value. Exception summary : {}", ExceptionLogUtils.summarize(ex));
            return new GetTestResponse("Fallback", "Guest", "Default message");
        }
    }

}
