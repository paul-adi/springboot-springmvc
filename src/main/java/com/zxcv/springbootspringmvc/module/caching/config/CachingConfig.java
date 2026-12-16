package com.zxcv.springbootspringmvc.module.caching.config;

import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;

@Slf4j
@EnableCaching
@Configuration(proxyBeanMethods = false)
public class CachingConfig implements CachingConfigurer {

    // if the cache (Redis) fails, log it and continue without cache instead of returning an error
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException ex, Cache cache, Object key) {
                log.warn("Cache read failed, calling the original method instead. Cache : {}. Key : {}. Exception summary : {}",
                        cache.getName(), key, ExceptionLogUtils.summarize(ex));
            }

            @Override
            public void handleCachePutError(RuntimeException ex, Cache cache, Object key, @Nullable Object value) {
                log.warn("Cache write failed. Cache : {}. Key : {}. Exception summary : {}",
                        cache.getName(), key, ExceptionLogUtils.summarize(ex));
            }

            @Override
            public void handleCacheEvictError(RuntimeException ex, Cache cache, Object key) {
                log.warn("Cache evict failed, old data may still be returned. Cache : {}. Key : {}. Exception summary : {}",
                        cache.getName(), key, ExceptionLogUtils.summarize(ex));
            }

            @Override
            public void handleCacheClearError(RuntimeException ex, Cache cache) {
                log.warn("Cache clear failed, old data may still be returned. Cache : {}. Exception summary : {}",
                        cache.getName(), ExceptionLogUtils.summarize(ex));
            }

        };
    }

}
