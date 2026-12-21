package com.zxcv.springbootspringmvc.module.ratelimit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    int limit(); // max requests per minute, required

    boolean failOpen() default true; // if Redis is down (true = allow, false = reject)

    String key() default ""; // SpEL, e.g. "#user". Empty = one counter for all callers

}
