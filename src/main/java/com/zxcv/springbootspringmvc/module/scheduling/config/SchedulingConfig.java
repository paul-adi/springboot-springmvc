package com.zxcv.springbootspringmvc.module.scheduling.config;

import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.task.SimpleAsyncTaskSchedulerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@EnableScheduling
@ConditionalOnProperty("app.scheduling.enabled")// jobs only run if this is true
@Configuration(proxyBeanMethods = false)
public class SchedulingConfig {

    // runs when a job throws an error, the next schedule still runs
    @Bean
    public SimpleAsyncTaskSchedulerCustomizer schedulerErrorHandler() {
        return scheduler -> scheduler.setErrorHandler(ex ->
                log.error("Scheduled job failed. Exception summary : {}", ExceptionLogUtils.summarize(ex)));
    }

}
