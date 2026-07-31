package com.rest.server.global.exception;

public record ErrorResponse(
        String code,
        String message
) {
}

