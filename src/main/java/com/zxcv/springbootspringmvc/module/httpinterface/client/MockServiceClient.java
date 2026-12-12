package com.zxcv.springbootspringmvc.module.httpinterface.client;

import com.zxcv.springbootspringmvc.module.httpinterface.dto.GetTestResponse;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.PostTestRequest;
import com.zxcv.springbootspringmvc.module.httpinterface.dto.PostTestResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

// Spring generates the implementation at startup, still using RestClient inside
@HttpExchange(url = "/personal/test", accept = "application/json")
public interface MockServiceClient {

    @GetExchange("/get-test/{name}")
    GetTestResponse getTest(@PathVariable String name, @RequestParam String message);

    @PostExchange(url = "/post-test", contentType = "application/json")
    PostTestResponse postTest(@RequestBody PostTestRequest request);

}
