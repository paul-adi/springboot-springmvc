package com.zxcv.springbootspringmvc.module.aop.aspect;

import com.zxcv.springbootspringmvc.common.logging.HttpLogUtils;
import com.zxcv.springbootspringmvc.module.aop.annotation.LogExecutionTime;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(2)
@Slf4j
@Aspect
@Component
public class LogExecutionTimeAspect {

    @Around("@annotation(logExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            log.info("{} finished in {} ms", joinPoint.getSignature().toShortString(), HttpLogUtils.elapsedMillis(start));
        }
    }

}
