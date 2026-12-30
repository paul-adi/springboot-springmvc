package com.zxcv.springbootspringmvc.module.springsecurity.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SpringSecurityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void currentUserTest_WrongPassword() throws Exception {
        mockMvc.perform(get("/spring-security/current-user").with(httpBasic("user", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH-401"));
    }

    @Test
    void currentUserTest_NoAuth() throws Exception {
        mockMvc.perform(get("/spring-security/current-user"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH-401"));
    }

    @Test
    void currentUserTest_Success() throws Exception {
        mockMvc.perform(get("/spring-security/current-user").with(httpBasic("user", "user1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"));
    }

    // fake logged-in user, skips password check
    @Test
    @WithMockUser(roles = "USER")
    void methodSecurityAdminTest_Forbidden() throws Exception {
        mockMvc.perform(get("/spring-security/method-security/admin"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-403"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void methodSecurityAdminTest_Success() throws Exception {
        mockMvc.perform(get("/spring-security/method-security/admin"))
                .andExpect(status().isOk());
    }

}
