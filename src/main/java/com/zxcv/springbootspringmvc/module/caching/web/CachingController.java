package com.zxcv.springbootspringmvc.module.caching.web;

import com.zxcv.springbootspringmvc.module.caching.service.CachingService;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/caching")
@RequiredArgsConstructor
public class CachingController {

    private final CachingService cachingService;

    @GetMapping("/cacheable-test")
    public GetTestResponse cacheableTest(@RequestParam String name) {
        return cachingService.cacheableTest(name);
    }

    @PutMapping("/cache-put-test")
    public GetTestResponse cachePutTest(@RequestParam String name) {
        return cachingService.cachePutTest(name);
    }

    @DeleteMapping("/cache-evict-test")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cacheEvictTest(@RequestParam String name) {
        cachingService.cacheEvictTest(name);
    }

    @DeleteMapping("/cache-evict-all-test")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cacheEvictAllTest() {
        cachingService.cacheEvictAllTest();
    }

    @GetMapping("/last-known-test")
    public GetTestResponse lastKnownTest(@RequestParam String name) {
        return cachingService.lastKnownTest(name);
    }

}
