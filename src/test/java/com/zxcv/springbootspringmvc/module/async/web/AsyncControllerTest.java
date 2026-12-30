package com.zxcv.springbootspringmvc.module.async.web;

import com.zxcv.springbootspringmvc.module.async.service.AsyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest// for integration test
@AutoConfigureMockMvc
class AsyncControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean// fake service
    private AsyncService asyncService;

    @BeforeEach
    void setUp() {
        when(asyncService.getData("profile")).thenReturn(CompletableFuture.completedFuture("profile data"));
    }

    @Test
    void getDataParallelSafeTest_Success() throws Exception {
        when(asyncService.getOrders("normal")).thenReturn(CompletableFuture.completedFuture("orders data"));

        mockMvc.perform(get("/async/get-data-parallel-safe").param("mode", "normal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("profile data"))
                .andExpect(jsonPath("$[1]").value("orders data"));
    }

    @Test
    void getDataParallelSafeTest_OrdersError() throws Exception {
        when(asyncService.getOrders("error"))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Order service is down")));

        mockMvc.perform(get("/async/get-data-parallel-safe").param("mode", "error"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("profile data"))
                .andExpect(jsonPath("$[1]").value("orders unavailable"));
    }

    @Test
    void getDataParallelSafeTest_OrdersTimeout() throws Exception {
        // never completed, so the controller must stop waiting by itself
        when(asyncService.getOrders("slow")).thenReturn(new CompletableFuture<>());

        mockMvc.perform(get("/async/get-data-parallel-safe").param("mode", "slow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("profile data"))
                .andExpect(jsonPath("$[1]").value("orders unavailable"));
    }

}