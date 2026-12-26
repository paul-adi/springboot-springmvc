package com.zxcv.springbootspringmvc.module.scheduling.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@ConditionalOnProperty("app.scheduling.enabled")// jobs only run if this is true
@Configuration(proxyBeanMethods = false)
public class SchedulingConfig {
}
