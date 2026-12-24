package com.zxcv.springbootspringmvc.module.async.service;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class AsyncService {

    @Async
    @SneakyThrows
    public void sendEmailAsync(String to) {
        log.info("Sending email to {}...", to);
        Thread.sleep(Duration.ofSeconds(2));
        log.info("Email sent to {}", to);
    }

    @Async
    @SneakyThrows
    public CompletableFuture<String> getData(String name) {
        log.info("Getting {}...", name);
        Thread.sleep(Duration.ofSeconds(2));
        log.info("Got {}", name);
        return CompletableFuture.completedFuture(name + " data");
    }

    @Async
    @SneakyThrows
    public CompletableFuture<String> getOrders(String mode) {
        log.info("Getting orders...");
        if ("error".equals(mode)) {
            throw new IllegalStateException("Order service is down");
        }
        Thread.sleep(Duration.ofSeconds("slow".equals(mode) ? 10 : 2));
        log.info("Got orders");
        return CompletableFuture.completedFuture("orders data");
    }

}
