package com.app.llmGateway.provider;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OllamaExceptionMapperTest {

    @Test
    void mapsOllamaModelNotFoundToUnprocessableEntity() {
        var exception = OllamaExceptionMapper.fromResponse(
                404,
                "{\"error\":\"model 'qwen3.5:41b' not found\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, exception.getStatus());
        assertEquals("MODEL_NOT_FOUND", exception.getCode());
    }

    @Test
    void mapsOtherClientErrorsToRequestRejected() {
        var exception = OllamaExceptionMapper.fromResponse(
                400,
                "{\"error\":\"invalid request\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, exception.getStatus());
        assertEquals("PROVIDER_REQUEST_REJECTED", exception.getCode());
    }

    @Test
    void mapsUnknownNotFoundToBadGateway() {
        var exception = OllamaExceptionMapper.fromResponse(
                404,
                "{\"error\":\"route not found\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertEquals("PROVIDER_ERROR", exception.getCode());
    }

    @Test
    void mapsProviderRateLimitToServiceUnavailable() {
        var exception = OllamaExceptionMapper.fromResponse(
                429,
                "{\"error\":\"too many requests\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        assertEquals("PROVIDER_RATE_LIMITED", exception.getCode());
    }

    @Test
    void mapsProviderServerErrorToBadGateway() {
        var exception = OllamaExceptionMapper.fromResponse(
                500,
                "{\"error\":\"internal failure\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertEquals("PROVIDER_ERROR", exception.getCode());
    }

    @Test
    void mapsHttpTimeoutToGatewayTimeout() {
        var exception = OllamaExceptionMapper.fromResponse(
                408,
                "{\"error\":\"request timed out\"}",
                new RuntimeException("upstream response")
        );

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, exception.getStatus());
        assertEquals("PROVIDER_TIMEOUT", exception.getCode());
    }

    @Test
    void mapsConnectionFailureToServiceUnavailable() {
        var exception = OllamaExceptionMapper.fromResourceAccess(
                new ResourceAccessException("Connection refused", new ConnectException("refused"))
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        assertEquals("PROVIDER_UNAVAILABLE", exception.getCode());
    }

    @Test
    void mapsTransportTimeoutToGatewayTimeout() {
        var exception = OllamaExceptionMapper.fromResourceAccess(
                new ResourceAccessException("Read timed out", new SocketTimeoutException("timed out"))
        );

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, exception.getStatus());
        assertEquals("PROVIDER_TIMEOUT", exception.getCode());
    }

    @Test
    void mapsInvalidResponseToBadGateway() {
        var exception = OllamaExceptionMapper.invalidResponse(null);

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertEquals("PROVIDER_INVALID_RESPONSE", exception.getCode());
    }
}
