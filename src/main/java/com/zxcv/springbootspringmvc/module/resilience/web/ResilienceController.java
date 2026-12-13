package com.zxcv.springbootspringmvc.module.resilience.web;

import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import com.zxcv.springbootspringmvc.module.resilience.service.ResilienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resilience")
@RequiredArgsConstructor
public class ResilienceController {

    private final ResilienceService resilienceService;

    @GetMapping("/retry-test")
    public GetTestResponse retryTest() {
        return resilienceService.retryTest();
    }

}
