package com.zxcv.springbootspringmvc.module.caching.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@EnableCaching
@Configuration(proxyBeanMethods = false)
public class CachingConfig {
}
