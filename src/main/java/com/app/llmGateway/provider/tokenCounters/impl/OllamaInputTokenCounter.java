package com.app.llmGateway.provider.tokenCounters.impl;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.provider.dto.ollama.OllamaErrorResponse;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.provider.tokenCounters.InputTokenCount;
import com.app.llmGateway.provider.tokenCounters.InputTokenCounter;
import com.app.llmGateway.types.BaseOptions;
import com.app.llmGateway.utils.OllamaRequestResponseConverter;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class OllamaInputTokenCounter implements InputTokenCounter {

    private final ObjectMapper objectMapper;
    private final RestClient ollamaRestClient;
    private final OllamaRequestResponseConverter requestResponseConverter;

    @Override
    public InputTokenCount countInputTokens(ChatRequest chatRequest) {
        OllamaRequest ollamaRequest = requestResponseConverter.convertChatToProviderRequest(chatRequest);

        BaseOptions options = ollamaRequest.getOptions();
        options.setNumPredict(1);
        ollamaRequest.setOptions(options);

        OllamaResponse ollamaResponse;
        ollamaResponse = ollamaRestClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ollamaRequest)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    OllamaErrorResponse ollamaErrorResponse = objectMapper.readValue(response.getBody(), OllamaErrorResponse.class);

                    throw new ProviderException(HttpStatus.valueOf(response.getStatusCode().value()), response.getStatusText(), ollamaErrorResponse.getError(), null);
                })
                .body(OllamaResponse.class);

        assert ollamaResponse != null;
        return new InputTokenCount(ollamaResponse.getPromptEvalCount(), ollamaResponse.getPromptEvalCachedCount());
    }
}
