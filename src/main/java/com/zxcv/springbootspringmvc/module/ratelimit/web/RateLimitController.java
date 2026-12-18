package com.zxcv.springbootspringmvc.module.ratelimit.web;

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
        rateLimitService.check(user, failOpen);
        return "Hello " + user;
    }

}
