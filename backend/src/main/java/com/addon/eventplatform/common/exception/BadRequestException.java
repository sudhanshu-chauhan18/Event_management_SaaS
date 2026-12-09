package com.addon.eventplatform.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown for invalid input / business-rule violations. Maps to HTTP 400. */
public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
