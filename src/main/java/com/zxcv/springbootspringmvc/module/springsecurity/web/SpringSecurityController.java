package com.zxcv.springbootspringmvc.module.springsecurity.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/spring-security")
public class SpringSecurityController {

    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "Public endpoint, no login needed");
    }

    // param "authentication" will be automatically filled by Spring with the currently logged-in user
    @GetMapping("/current-user")
    public Map<String, Object> currentUser(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }

    @GetMapping("/admin")
    public Map<String, String> admin(Authentication authentication) {
        return Map.of("message", "Hello admin " + authentication.getName());
    }

    // role check on the method, not on the URL
    @GetMapping("/method-security/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> methodSecurityAdmin(Authentication authentication) {
        return Map.of("message", "Hello admin " + authentication.getName() + ", protected by @PreAuthorize");
    }

    // only the owner or ADMIN can access
    @GetMapping("/method-security/user-detail/{username}")
    @PreAuthorize("hasRole('ADMIN') or #username == authentication.name")// written in SpEL (Spring Expression Language)
    public Map<String, String> methodSecurityUserDetail(@PathVariable String username) {
        return Map.of("username", username, "message", "Detail of user " + username);
    }

}
