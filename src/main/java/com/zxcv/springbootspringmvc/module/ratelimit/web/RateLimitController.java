package com.zxcv.springbootspringmvc.module.ratelimit.web;

import com.zxcv.springbootspringmvc.module.aop.annotation.LogExecutionTime;
import com.zxcv.springbootspringmvc.module.ratelimit.annotation.RateLimit;
import com.zxcv.springbootspringmvc.module.ratelimit.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rate-limit")
@RequiredArgsConstructor
public class RateLimitController {

    private final RateLimitService rateLimitService;

    // failOpen is a request param only for testing, in a real API the server decides it per endpoint
    @GetMapping("/check")
    public String check(@RequestParam String user, @RequestParam boolean failOpen) {
        rateLimitService.check(user, 5, failOpen);
        return "Hello " + user;
    }

    @RateLimit(limit = 4)
    @GetMapping("/check-with-annotation")
    public String checkWithAnnotation() {
        return "Hello";
    }

    @RateLimit(limit = 4, failOpen = false)
    @GetMapping("/check-with-annotation-fail-closed")
    public String checkWithAnnotationFailClosed() {
        return "Hello";
    }

    @RateLimit(key = "#user", limit = 3)
    @GetMapping("/check-with-annotation-per-user")
    public String checkWithAnnotationPerUser(@RequestParam String user) {
        return "Hello " + user;
    }

    @LogExecutionTime
    @RateLimit(key = "#user", limit = 2)
    @GetMapping("/order-test")
    public String orderTest(@RequestParam String user) {
        return "Hello " + user;
    }

}
