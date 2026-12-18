package com.zxcv.springbootspringmvc.module.ratelimit.service;

import com.zxcv.springbootspringmvc.common.error.BusinessException;
import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import com.zxcv.springbootspringmvc.module.ratelimit.error.RateLimitErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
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

    public void check(String user, boolean failOpen) {
        // the counter starts again from 0 at every new minute on the clock
        long window = Instant.now().getEpochSecond() / WINDOW.toSeconds();
        String key = "rate-limit:" + user + ":" + window;
        Long count;
        try {
            count = redisTemplate.opsForValue().increment(key);// add 1 to the counter, a new key starts at 1
            if (count != null && count == 1) {
                redisTemplate.expire(key, WINDOW);// first request in this window, remove the key after the window ends
            }
        } catch (DataAccessException ex) {
            if (failOpen) {
                // fail open : if Redis is down, allow the request instead of blocking everyone
                log.warn("Rate limit check skipped, Redis is unavailable. User : {}. Exception summary : {}",
                        user, ExceptionLogUtils.summarize(ex));
                return;
            }
            // fail closed : if Redis is down, reject the request because the limit can't be checked
            log.error("Rate limit check failed, request is rejected. User : {}. Exception summary : {}",
                    user, ExceptionLogUtils.summarize(ex));
            throw new BusinessException(RateLimitErrorCode.UNAVAILABLE, ex);
        }

        log.info("Rate limit. User : {}. Count : {} / {}", user, count, LIMIT);
        if (count != null && count > LIMIT) {
            throw new BusinessException(RateLimitErrorCode.TOO_MANY_REQUESTS);
        }
    }

}
