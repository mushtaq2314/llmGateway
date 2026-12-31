package com.app.llmGateway.exception;

import com.app.llmGateway.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ErrorResponse> userNotFound(UserNotFoundException e) {
        log.warn("User lookup failed", e);
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "USER_NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(ProviderException.class)
    ResponseEntity<ErrorResponse> providerFailure(ProviderException e) {
        String causeType = e.getCause() == null
                ? "none"
                : e.getCause().getClass().getSimpleName();
        log.warn("Provider failure code={}, status={}, causeType={}",
                e.getCode(), e.getStatus().value(), causeType);
        return ResponseEntity.status(e.getStatus())
                .body(new ErrorResponse(e.getStatus().value(), e.getCode(), e.getPublicMessage()));
    }

    @ExceptionHandler(QuotaExceededException.class)
    ResponseEntity<ErrorResponse> quotaExceeded(QuotaExceededException e) {
        String causeType = e.getCause() == null
                ? "none"
                : e.getCause().getClass().getSimpleName();
        log.warn("Quota exceeded code={}, status={}, causeType={}",
                e.getCode(), e.getStatus().value(), causeType);

        return ResponseEntity.status(e.getStatus())
                .body(new ErrorResponse(e.getStatus().value(), e.getCode(), e.getPublicMessage()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception e) {
        log.error("Unhandled API exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .body(new ErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "INTERNAL_SERVER_ERROR",
                        "Internal server error."));
    }
}
