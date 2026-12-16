package com.zxcv.springbootspringmvc.module.caching.config;

import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

@Configuration(proxyBeanMethods = false)
public class RedisCachingConfig {

    // store values as JSON, and set different expiry per cache
    @Bean
    RedisCacheManagerBuilderCustomizer redisCacheCustomizer() {
        var json = RedisSerializationContext.SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(GetTestResponse.class));
        return builder -> builder
                .withCacheConfiguration("greetings", RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(10))
                        .serializeValuesWith(json))
                .withCacheConfiguration("last-known-greetings", RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofHours(1))
                        .serializeValuesWith(json));
    }

}
