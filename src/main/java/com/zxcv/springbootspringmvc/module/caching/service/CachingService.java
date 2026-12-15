package com.zxcv.springbootspringmvc.module.caching.service;

import com.zxcv.springbootspringmvc.module.httpinterface.client.MockServiceClient;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CachingService {

    private final MockServiceClient mockServiceClient;
    private final CacheManager cacheManager;

    // cache "greetings" with key = name, this method only runs if the key is not in cache yet
    @Cacheable("greetings")
    public GetTestResponse cacheableTest(String name) {
        log.info("Calling mock-service for {}...", name);
        return mockServiceClient.getTest(name, "Hello!");
    }

    // always runs, then replaces the data in cache
    @CachePut("greetings")
    public GetTestResponse cachePutTest(String name) {
        log.info("Refreshing cache for {}...", name);
        return mockServiceClient.getTest(name, "Hello!");
    }

    // remove one data from cache, the next request will call mock-service again
    @CacheEvict("greetings")
    public void cacheEvictTest(String name) {
        log.info("Removing {} from cache...", name);
    }

    // remove all data in cache "greetings"
    @CacheEvict(value = "greetings", allEntries = true)
    public void cacheEvictAllTest() {
        log.info("Removing all data from cache...");
    }

    // always call mock-service, the cache is only used as a backup when it fails
    public GetTestResponse lastKnownTest(String name) {
        Cache lastKnown = Objects.requireNonNull(
                cacheManager.getCache("last-known-greetings"),
                "Cache 'last-known-greetings' is not configured in spring.cache.cache-names"
        );

        try {
            log.info("Calling mock-service for {}...", name);
            GetTestResponse response = mockServiceClient.getTest(name, "Hello!");
            lastKnown.put(name, response); // save as backup
            return response;
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            GetTestResponse cached = lastKnown.get(name, GetTestResponse.class);
            if (cached == null) {
                throw ex; // backup is null, throw error
            }
            log.warn("mock-service is unavailable, using last known data for {}", name);
            return cached;
        }
    }

}
