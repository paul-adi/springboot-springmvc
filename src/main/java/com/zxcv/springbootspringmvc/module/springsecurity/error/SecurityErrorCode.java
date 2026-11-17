package com.zxcv.springbootspringmvc.module.springsecurity.error;

import com.zxcv.springbootspringmvc.common.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum SecurityErrorCode implements ErrorCode {

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH-401", "Authentication is required"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH-403", "You do not have permission to access this resource");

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
