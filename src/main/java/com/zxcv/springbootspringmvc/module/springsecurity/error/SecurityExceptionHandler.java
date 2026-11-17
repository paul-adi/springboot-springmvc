package com.zxcv.springbootspringmvc.module.springsecurity.error;

import com.zxcv.springbootspringmvc.common.error.GlobalExceptionHandler;
import com.zxcv.springbootspringmvc.common.logging.ExceptionLogUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed. Exception summary : {}", ExceptionLogUtils.summarize(ex));
        var errorCode = SecurityErrorCode.UNAUTHORIZED;
        return ResponseEntity.status(errorCode.status())
                .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"springboot-springmvc\"")
                .body(GlobalExceptionHandler.buildProblemDetail(errorCode));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied. Exception summary : {}", ExceptionLogUtils.summarize(ex));
        return GlobalExceptionHandler.buildProblemDetail(SecurityErrorCode.FORBIDDEN);
    }

}
