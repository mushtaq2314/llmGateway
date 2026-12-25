package com.app.llmGateway.provider;

import com.app.llmGateway.exception.ProviderException;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OllamaExceptionMapper {
    private static final Pattern ERROR_FIELD =
            Pattern.compile("\"error\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"", Pattern.DOTALL);
    private static final Pattern MODEL_NOT_FOUND =
            Pattern.compile("(?is)\\bmodel\\b.*\\bnot found\\b");

    private OllamaExceptionMapper() {
    }

    static ProviderException fromResponse(RestClientResponseException exception) {
        return fromResponse(
                exception.getStatusCode().value(),
                exception.getResponseBodyAsString(),
                exception
        );
    }

    static ProviderException fromResponse(int status, String body, Throwable cause) {
        String ollamaMessage = extractError(body);

        if (status == HttpStatus.NOT_FOUND.value() && MODEL_NOT_FOUND.matcher(ollamaMessage).find()) {
            return new ProviderException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "MODEL_NOT_FOUND",
                    "The requested model is not available in Ollama.",
                    cause
            );
        }

        if (status == HttpStatus.REQUEST_TIMEOUT.value()
                || status == HttpStatus.GATEWAY_TIMEOUT.value()) {
            return timeout(cause);
        }

        if (status == HttpStatus.TOO_MANY_REQUESTS.value()) {
            return new ProviderException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PROVIDER_RATE_LIMITED",
                    "Ollama is temporarily rate-limiting requests. Try again shortly.",
                    cause
            );
        }

        if (isRequestRejection(status)) {
            return new ProviderException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "PROVIDER_REQUEST_REJECTED",
                    "Ollama rejected the request. Check the model and request options.",
                    cause
            );
        }

        return new ProviderException(
                HttpStatus.BAD_GATEWAY,
                "PROVIDER_ERROR",
                "Ollama returned an error while processing the request.",
                cause
        );
    }

    static ProviderException fromResourceAccess(ResourceAccessException exception) {
        if (hasTimeoutCause(exception)) {
            return timeout(exception);
        }

        return new ProviderException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "PROVIDER_UNAVAILABLE",
                "Ollama is temporarily unavailable. Please try again.",
                exception
        );
    }

    static ProviderException invalidResponse(Throwable cause) {
        return new ProviderException(
                HttpStatus.BAD_GATEWAY,
                "PROVIDER_INVALID_RESPONSE",
                "Ollama returned an invalid response.",
                cause
        );
    }

    private static ProviderException timeout(Throwable cause) {
        return new ProviderException(
                HttpStatus.GATEWAY_TIMEOUT,
                "PROVIDER_TIMEOUT",
                "Ollama did not respond before the request timed out.",
                cause
        );
    }

    private static boolean isRequestRejection(int status) {
        return status >= 400 && status < 500
                && status != HttpStatus.UNAUTHORIZED.value()
                && status != HttpStatus.FORBIDDEN.value()
                && status != HttpStatus.NOT_FOUND.value();
    }

    private static boolean hasTimeoutCause(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }

    private static String extractError(String body) {
        Matcher matcher = ERROR_FIELD.matcher(body == null ? "" : body);
        return matcher.find() ? matcher.group(1).toLowerCase(Locale.ROOT) : "";
    }
}
