package com.zxcv.springbootspringmvc.module.springsecurity.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        @Valid @NotEmpty List<User> users,
        @Valid @NotNull Jwt jwt
) {

    public record User(
            @NotBlank
            @Pattern(regexp = "^[a-zA-Z0-9._-]+$")// only letters, numbers, dot, underscore, dash
            String username,

            @NotBlank
            @Pattern(regexp = "^\\{bcrypt}.+$")// must start with "{bcrypt}"
            String password,

            @NotEmpty List<String> roles
    ) {
    }

    public record Jwt(
            @NotBlank
            @Size(min = 32)
            String secret,// HS256 needs a key of at least 256 bits (32 bytes)

            @NotNull Duration expiration
    ) {
    }

}
