package com.zxcv.springbootspringmvc.module.scheduling.job;

import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import com.zxcv.springbootspringmvc.module.scheduling.service.JobLockService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulingJob {

    private final JobLockService jobLockService;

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
        // lock time must be shorter than the schedule (10 sec), so the next run can get the lock
        if (!jobLockService.tryLock("report-job", Duration.ofSeconds(8))) {
            log.info("Report job skipped, another instance is running it");
            return;
        }
        log.info("Creating report...");
    }

    // one error stops the loop, so jane never gets the invoice
    @Scheduled(cron = "*/5 * * * * *", zone = "Asia/Jakarta")
    public void sendInvoiceJob() {
        for (var user : List.of("john", "error", "jane")) {
            sendInvoice(user);
        }
    }

    // one error only affects one user
    @Scheduled(cron = "*/5 * * * * *", zone = "Asia/Jakarta")
    public void sendInvoiceSafeJob() {
        for (var user : List.of("john", "error", "jane")) {
            try {
                sendInvoice(user);
            } catch (Exception ex) {
                log.error("Failed to send invoice to {}. Exception summary : {}", user, ExceptionLogUtils.summarize(ex));
            }
        }
    }

    private void sendInvoice(String user) {
        if ("error".equals(user)) {
            throw new IllegalStateException("Invoice service is down");
        }
        log.info("Invoice sent to {}", user);
    }

}
