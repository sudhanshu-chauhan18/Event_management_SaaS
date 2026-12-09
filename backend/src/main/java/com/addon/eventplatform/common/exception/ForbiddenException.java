package com.addon.eventplatform.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an authenticated principal tries to touch a resource that is not
 * theirs (cross-organization access). Maps to HTTP 403. Central to the
 * server-side access control the brief requires.
 */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
