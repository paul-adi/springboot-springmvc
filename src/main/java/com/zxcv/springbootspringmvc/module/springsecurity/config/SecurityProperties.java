package com.zxcv.springbootspringmvc.module.springsecurity.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        @Valid @NotEmpty List<User> users
) {

    public record User(
            // only letters, numbers, dot, underscore, dash
            @NotBlank @Pattern(regexp = "^[a-zA-Z0-9._-]+$") String username,

            // password must be hashed with bcrypt
            @NotBlank @Pattern(regexp = "^\\{bcrypt}.+$") String password,

            @NotEmpty List<String> roles
    ) {
    }

}
