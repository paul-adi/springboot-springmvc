package com.zxcv.springbootspringmvc.module.aop.web;

import com.zxcv.springbootspringmvc.module.aop.annotation.LogExecutionTime;
import com.zxcv.springbootspringmvc.module.aop.service.AopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/aop")
@RequiredArgsConstructor
public class AopController {

    private final AopService aopService;

    @LogExecutionTime
    @GetMapping("/execution-time-test")
    public String executionTimeTest() {
        return aopService.executionTimeTest();
    }

}
