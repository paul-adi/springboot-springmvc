package com.zxcv.springbootspringmvc.module.ratelimit.aspect;

import com.zxcv.springbootspringmvc.module.ratelimit.annotation.RateLimit;
import com.zxcv.springbootspringmvc.module.ratelimit.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimitService rateLimitService;

    @Around("@annotation(rateLimit)")
    public Object checkRateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        // one counter per method, shared by all users (for now)
        String key = joinPoint.getSignature().toShortString();

        // throws an exception if the limit is exceeded, so proceed() is never called
        rateLimitService.check(key, rateLimit.limit(), rateLimit.failOpen());
        return joinPoint.proceed();
    }

}
