package com.zxcv.springbootspringmvc.module.scheduling.job;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
public class SchedulingJob {

    @SneakyThrows
    @Scheduled(fixedDelayString = "2s")// wait 2 sec after the previous run is finished
    public void fixedDelayJob() {
        log.info("Fixed delay job started");
        Thread.sleep(Duration.ofSeconds(3));// simulate a slow job
        log.info("Fixed delay job finished");
    }

    @SneakyThrows
    @Scheduled(fixedRateString = "2s")// start every 2 sec, even if the previous run is not finished
    public void fixedRateJob() {
        log.info("Fixed rate job started");
        Thread.sleep(Duration.ofSeconds(3));// simulate a slow job
        log.info("Fixed rate job finished");
    }

    // the schedule is in application.yaml, so it can be different per environment
    @Scheduled(cron = "${app.scheduling.report-cron}", zone = "Asia/Jakarta")
    public void reportJob() {
        log.info("Creating report...");
    }

}
