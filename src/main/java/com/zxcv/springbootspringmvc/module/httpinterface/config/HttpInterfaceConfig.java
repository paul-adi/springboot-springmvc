package com.zxcv.springbootspringmvc.module.httpinterface.config;

import com.zxcv.springbootspringmvc.module.httpinterface.client.MockServiceClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
// base URL is configured in application.yaml : spring.http.serviceclient.<group>
@ImportHttpServices(group = "mock-service", types = MockServiceClient.class)
public class HttpInterfaceConfig {
}
