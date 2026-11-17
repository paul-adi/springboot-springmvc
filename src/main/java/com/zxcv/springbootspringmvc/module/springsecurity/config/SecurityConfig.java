package com.zxcv.springbootspringmvc.module.springsecurity.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity// enable the @PreAuthorize annotation
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationEntryPoint authenticationEntryPoint,
            AccessDeniedHandler accessDeniedHandler
    ) {
        http
                // disable the Cross-Site Request Forgery protection (API is only called by non-browser clients)
                .csrf(AbstractHttpConfigurer::disable)
                // Spring Security will never create / use session
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // activate login mechanism with HTTP basic. Spring will install :
                // 1. BasicAuthenticationFilter : validate header Authorization Basic xxx
                // 2. our entry point : if password is wrong, forward 401 to @RestControllerAdvice
                .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // rules are checked from top to bottom, first match wins
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**").permitAll()// permit all requests to all paths under a specific path
                        .requestMatchers("/actuator/**").hasRole("ADMIN")// require role ADMIN for all paths under a specific path
                        .requestMatchers("/spring-security/public").permitAll()// permit all requests to a specific path
                        .requestMatchers("/spring-security/admin/**").hasRole("ADMIN")// require role ADMIN for all paths under a specific path
                        .requestMatchers("/spring-security/**").authenticated()// require authentication for all paths under a specific path
                        .anyRequest().permitAll());// permit all other requests

        return http.build();
    }

    // used for checking the input password. delegating means it reads the prefix ({noop}, {bcrypt}, ...) to decide how to check the password
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // used by Spring for searching user by username when login (users are stored in memory)
    @Bean
    UserDetailsService userDetailsService(SecurityProperties properties) {
        var users = properties.users()
                .stream()
                .map(user -> User.withUsername(user.username())
                        .password(user.password())
                        .roles(user.roles().toArray(String[]::new))
                        .build())
                .toList();
        return new InMemoryUserDetailsManager(users);
    }

    // forward 401 from security filter to @RestControllerAdvice
    @Bean
    AuthenticationEntryPoint authenticationEntryPoint(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver
    ) {
        return (request, response, ex) -> resolver.resolveException(request, response, null, ex);
    }

    // forward 403 from security filter to @RestControllerAdvice
    @Bean
    AccessDeniedHandler accessDeniedHandler(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver
    ) {
        return (request, response, ex) -> resolver.resolveException(request, response, null, ex);
    }

}
