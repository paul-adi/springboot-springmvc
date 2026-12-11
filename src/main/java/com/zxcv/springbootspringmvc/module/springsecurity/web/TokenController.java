package com.zxcv.springbootspringmvc.module.springsecurity.web;

import com.zxcv.springbootspringmvc.module.springsecurity.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/spring-security")
@RequiredArgsConstructor
public class TokenController {

    private final JwtEncoder jwtEncoder;
    private final SecurityProperties properties;

    // used for generate JWT token using basic auth
    @PostMapping("/token")
    Map<String, Object> token(Authentication authentication) {
        Instant now = Instant.now();
        Duration expiration = properties.jwt().expiration();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(Objects::nonNull)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .toList();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("springboot-springmvc")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .claim("roles", roles)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return Map.of("accessToken", token, "tokenType", "Bearer", "expiresIn", expiration.toSeconds());
    }

}
