package com.zxcv.springbootspringmvc.module.ratelimit.service;

import com.zxcv.springbootspringmvc.common.error.BusinessException;
import com.zxcv.springbootspringmvc.module.ratelimit.error.RateLimitErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final int LIMIT = 5;// max requests per window
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final StringRedisTemplate redisTemplate;

    public void check(String user) {
        // the counter starts again from 0 at every new minute on the clock
        long window = Instant.now().getEpochSecond() / WINDOW.toSeconds();
        String key = "rate-limit:" + user + ":" + window;

        Long count = redisTemplate.opsForValue().increment(key);// add 1 to the counter, a new key starts at 1
        if (count != null && count == 1) {
            redisTemplate.expire(key, WINDOW);// first request in this window, remove the key after the window ends
        }

        log.info("Rate limit. User : {}. Count : {} / {}", user, count, LIMIT);
        if (count != null && count > LIMIT) {
            throw new BusinessException(RateLimitErrorCode.TOO_MANY_REQUESTS);
        }
    }

}
