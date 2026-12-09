package com.addon.eventplatform.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Base application exception carrying an HTTP status, so services can signal
 * "this is a 404 / 403 / 409 ..." without knowing about the web layer.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
