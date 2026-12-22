package com.zxcv.springbootspringmvc.module.ratelimit.aspect;

import com.zxcv.springbootspringmvc.module.ratelimit.annotation.RateLimit;
import com.zxcv.springbootspringmvc.module.ratelimit.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;

@Order(1)// must run first, so rejected requests don't reach other aspects
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final ParameterNameDiscoverer PARAMETER_NAMES = new DefaultParameterNameDiscoverer();

    private final RateLimitService rateLimitService;

    @Around("@annotation(rateLimit)")
    public Object checkRateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        // one counter per method, plus per key value if a key is set (e.g. per user)
        String key = joinPoint.getSignature().toShortString();
        if (!rateLimit.key().isBlank()) {
            key = key + ":" + evaluateKey(joinPoint, rateLimit.key());
        }

        // throws an exception if the limit is exceeded, so proceed() is never called
        rateLimitService.check(key, rateLimit.limit(), rateLimit.failOpen());
        return joinPoint.proceed();
    }

    // read the key from the method parameters, e.g. "#user" -> the value of parameter "user"
    private String evaluateKey(ProceedingJoinPoint joinPoint, String expression) {
        var method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        var context = new MethodBasedEvaluationContext(joinPoint.getTarget(), method, joinPoint.getArgs(), PARAMETER_NAMES);
        Object value = PARSER.parseExpression(expression).getValue(context);
        if (value == null) {
            throw new IllegalStateException("@RateLimit key '" + expression + "' is null in " + method.getName());
        }
        return value.toString();
    }

}
