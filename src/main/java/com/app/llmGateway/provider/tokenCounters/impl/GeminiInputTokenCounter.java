package com.app.llmGateway.provider.tokenCounters.impl;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.provider.dto.gemini.GeminiErrorResponse;
import com.app.llmGateway.provider.dto.gemini.GeminiRequest;
import com.app.llmGateway.provider.tokenCounters.InputTokenCount;
import com.app.llmGateway.provider.tokenCounters.InputTokenCounter;
import com.app.llmGateway.provider.tokenCounters.dto.gemini.GeminiCountInputTokensRequest;
import com.app.llmGateway.provider.tokenCounters.dto.gemini.GeminiCountInputTokensResponse;
import com.app.llmGateway.utils.GeminiRequestResponseConverter;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class GeminiInputTokenCounter implements InputTokenCounter {

    private final ObjectMapper objectMapper;
    private final RestClient geminiRestClient;
    private final GeminiRequestResponseConverter requestResponseConverter;

    @Override
    public InputTokenCount countInputTokens(ChatRequest chatRequest) {
        GeminiCountInputTokensRequest geminiCountInputTokensRequest = new GeminiCountInputTokensRequest();

        GeminiRequest geminiRequest =requestResponseConverter.convertChatToProviderRequest(chatRequest);
        geminiCountInputTokensRequest.setGenerateContentRequest(geminiRequest);

        GeminiCountInputTokensResponse geminiCountInputTokensResponse;

        try {
            geminiCountInputTokensResponse = geminiRestClient.post()
                    .uri("/v1/" + geminiRequest.getModel() + ":countTokens")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(geminiCountInputTokensRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        GeminiErrorResponse geminiErrorResponse = objectMapper.readValue(response.getBody(), GeminiErrorResponse.class);

                        throw new ProviderException(HttpStatus.valueOf(geminiErrorResponse.getError().getCode()),
                                geminiErrorResponse.getError().getStatus(), geminiErrorResponse.getError().getMessage(), null);
                    })
                    .body(GeminiCountInputTokensResponse.class);
        } catch (ResourceAccessException e) {
            throw new ProviderException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "GOOGLE_GEMINI_UNAVAILABLE",
                    "Unable to connect to Google Gemini.", e);
        }

        assert geminiCountInputTokensResponse != null;
        return new InputTokenCount(geminiCountInputTokensResponse.getTotalTokens(), geminiCountInputTokensResponse.getCachedContentTokenCount());
    }
}
