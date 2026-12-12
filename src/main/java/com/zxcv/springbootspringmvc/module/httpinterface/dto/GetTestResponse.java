package com.zxcv.springbootspringmvc.module.httpinterface.dto;

public record GetTestResponse(
        String status,
        String name,
        String message
) {
}
