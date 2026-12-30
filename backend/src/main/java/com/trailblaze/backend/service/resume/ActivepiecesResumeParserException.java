package com.trailblaze.backend.service.resume;

import org.springframework.http.HttpStatus;

public class ActivepiecesResumeParserException extends RuntimeException {

    public enum FailureType {
        NOT_CONFIGURED,
        UPSTREAM_HTTP,
        TIMEOUT,
        CONNECTION,
        INVALID_RESPONSE
    }

    private final FailureType failureType;
    private final HttpStatus status;

    public ActivepiecesResumeParserException(
            FailureType failureType,
            HttpStatus status,
            String message) {
        super(message);
        this.failureType = failureType;
        this.status = status;
    }

    public ActivepiecesResumeParserException(
            FailureType failureType,
            HttpStatus status,
            String message,
            Throwable cause) {
        super(message, cause);
        this.failureType = failureType;
        this.status = status;
    }

    public FailureType failureType() {
        return failureType;
    }

    public HttpStatus status() {
        return status;
    }
}
