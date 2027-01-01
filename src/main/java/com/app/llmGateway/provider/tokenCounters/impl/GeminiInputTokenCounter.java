package com.app.llmGateway.provider.tokenCounters.impl;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.provider.dto.gemini.GeminiRequest;
import com.app.llmGateway.provider.tokenCounters.InputTokenCount;
import com.app.llmGateway.provider.tokenCounters.InputTokenCounter;
import com.app.llmGateway.provider.tokenCounters.dto.gemini.GeminiCountInputTokensRequest;
import com.app.llmGateway.provider.tokenCounters.dto.gemini.GeminiCountInputTokensResponse;
import com.app.llmGateway.utils.GeminiRequestResponseConverter;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@AllArgsConstructor
public class GeminiInputTokenCounter implements InputTokenCounter {

    private RestClient geminiRestClient;
    private GeminiRequestResponseConverter requestResponseConverter;

    @Override
    public InputTokenCount countInputTokens(ChatRequest chatRequest) {
        GeminiCountInputTokensRequest geminiCountInputTokensRequest = new GeminiCountInputTokensRequest();

        GeminiRequest geminiRequest =requestResponseConverter.convertChatToProviderRequest(chatRequest);
        geminiCountInputTokensRequest.setGenerateContentRequest(geminiRequest);

        GeminiCountInputTokensResponse geminiCountInputTokensResponse;

        geminiCountInputTokensResponse = geminiRestClient.post()
                .uri("/v1/" + geminiRequest.getModel() + ":countTokens")
                .contentType(MediaType.APPLICATION_JSON)
                .body(geminiCountInputTokensRequest)
                .retrieve()
                .body(GeminiCountInputTokensResponse.class);

        assert geminiCountInputTokensResponse != null;
        return new InputTokenCount(geminiCountInputTokensResponse.getTotalTokens(), geminiCountInputTokensResponse.getCachedContentTokenCount());
    }
}
