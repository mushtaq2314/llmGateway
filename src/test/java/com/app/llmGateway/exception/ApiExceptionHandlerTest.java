package com.app.llmGateway.exception;

import com.app.llmGateway.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiExceptionHandlerTest {

    @Test
    void mapsUnavailableProviderToServiceUnavailableResponse() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        ProviderException exception = new ProviderException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "PROVIDER_UNAVAILABLE",
                "The provider is unavailable.",
                new ResourceAccessException("Connection refused")
        );

        ResponseEntity<ErrorResponse> response = handler.providerFailure(exception);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("PROVIDER_UNAVAILABLE", response.getBody().getCode());
        assertEquals("The provider is unavailable.", response.getBody().getMessage());
    }
}
