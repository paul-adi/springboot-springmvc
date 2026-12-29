package com.zxcv.springbootspringmvc.module.scheduling.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class JobLockService {

    private final StringRedisTemplate redisTemplate;

    // true = this instance gets the lock, false = another instance already has it
    public boolean tryLock(String jobName, Duration lockTime) {
        String key = "job-lock:" + jobName;
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, "locked", lockTime));
    }

}
