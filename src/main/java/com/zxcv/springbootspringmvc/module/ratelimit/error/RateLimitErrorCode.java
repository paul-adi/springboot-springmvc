package com.zxcv.springbootspringmvc.module.ratelimit.error;

import com.zxcv.springbootspringmvc.common.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum RateLimitErrorCode implements ErrorCode {

    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "RATE-429", "Too many requests, please try again later"),
    UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "RATE-503", "Service is temporarily unavailable, please try again later");

    private final HttpStatus status;
    private final String code;
    private final String message;

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

}
