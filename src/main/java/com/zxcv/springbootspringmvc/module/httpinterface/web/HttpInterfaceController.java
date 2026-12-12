package com.zxcv.springbootspringmvc.module.httpinterface.web;

import com.zxcv.springbootspringmvc.module.httpinterface.client.MockServiceClient;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.PostTestRequest;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.PostTestResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/http-interface")
@RequiredArgsConstructor
public class HttpInterfaceController {

    private final MockServiceClient mockServiceClient;

    @GetMapping("/get-test")
    public GetTestResponse getTest() {
        return mockServiceClient.getTest("John Doe", "Hello!");
    }

    @PostMapping("/post-test")
    public PostTestResponse postTest(@RequestBody PostTestRequest body) {
        return mockServiceClient.postTest(body);
    }

}
