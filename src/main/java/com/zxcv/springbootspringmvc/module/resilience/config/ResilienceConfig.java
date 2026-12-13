package com.zxcv.springbootspringmvc.module.resilience.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

@EnableResilientMethods// enables Spring Framework 7 @Retryable and @ConcurrencyLimit
@Configuration(proxyBeanMethods = false)
public class ResilienceConfig {
}
