package com.zxcv.springbootspringmvc.module.httpinterface.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HttpInterfaceControllerTest {

    // fake mock-service on a random port, so the test does not need the real one to be running
    private static HttpServer server;
    private static volatile String receivedRequest;
    private static volatile String receivedBody;

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void mockServiceProperties(DynamicPropertyRegistry registry) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/mock-service/personal/test/get-test", exchange -> respond(exchange, """
                {"status":"Success","name":"John Doe","message":"Hello!"}"""));
        server.createContext("/mock-service/personal/test/post-test", exchange -> respond(exchange, """
                {"status":"Success","message":"Hi!"}"""));
        server.start();

        registry.add("app.clients.mock-service.base-url",
                () -> "http://localhost:" + server.getAddress().getPort() + "/mock-service");
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @Test
    void getTest_Success() throws Exception {
        mockMvc.perform(get("/http-interface/get-test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Success"))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.message").value("Hello!"));

        assertThat(receivedRequest)
                .isEqualTo("GET /mock-service/personal/test/get-test/John Doe?message=Hello!");
    }

    @Test
    void postTest_Success() throws Exception {
        mockMvc.perform(post("/http-interface/post-test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Hi!"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Success"))
                .andExpect(jsonPath("$.message").value("Hi!"));

        assertThat(receivedRequest).isEqualTo("POST /mock-service/personal/test/post-test");
        assertThat(receivedBody).isEqualTo("""
                {"message":"Hi!"}""");
    }

    private static void respond(HttpExchange exchange, String json) throws IOException {
        try (exchange) {
            var uri = exchange.getRequestURI();
            receivedRequest = exchange.getRequestMethod() + " " + uri.getPath()
                    + (uri.getQuery() != null ? "?" + uri.getQuery() : "");
            receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            byte[] response = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", MediaType.APPLICATION_JSON_VALUE);
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
        }
    }

}
