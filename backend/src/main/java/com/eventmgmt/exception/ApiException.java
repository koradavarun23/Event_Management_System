package com.eventmgmt.exception;

import org.springframework.http.HttpStatus;

/**
 * Runtime exception carrying the intended HTTP status code and error message.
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
