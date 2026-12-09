package com.addon.eventplatform.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when an entity lookup fails. Maps to HTTP 404. */
public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
