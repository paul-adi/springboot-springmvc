package com.zxcv.springbootspringmvc.module.aop.service;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
public class AopService {

    @SneakyThrows
    public String executionTimeTest() {
        log.info("Start executionTimeTest...");
        Thread.sleep(Duration.ofMillis(500)); // simulate a slow process
        return "Done";
    }

}
