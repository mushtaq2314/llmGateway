package com.app.llmGateway.exception;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class QuotaExceededException extends RuntimeException {
    private final HttpStatus status = HttpStatus.FORBIDDEN;
    private final String code = "QUOTA_EXCEEDED";
    private final String publicMessage = "You have exceeded your quota, please wait or request your admin for additional quota.";

    public QuotaExceededException(Throwable cause) {
        super(cause);
    }
}
