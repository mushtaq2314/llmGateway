package com.app.llmGateway.exception;

import org.springframework.http.HttpStatus;

public class ProviderException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    private final String publicMessage;

    public ProviderException(HttpStatus status, String code, String publicMessage, Throwable cause) {
        super(code, cause);
        this.status = status;
        this.code = code;
        this.publicMessage = publicMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getPublicMessage() {
        return publicMessage;
    }
}
