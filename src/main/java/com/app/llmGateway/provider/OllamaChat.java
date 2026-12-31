package com.app.llmGateway.provider;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.provider.dto.ollama.OllamaErrorResponse;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.utils.OllamaRequestResponseConverter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@AllArgsConstructor
public class OllamaChat implements LLMProvider {

    private final ObjectMapper objectMapper;
    private final RestClient ollamaRestClient;
    private final OllamaRequestResponseConverter converter;

    @Override
    public ChatResponse generate(ChatRequest chatRequest) {

        OllamaRequest ollamaRequest = converter.convertChatToProviderRequest(chatRequest);

        log.debug("Generated OllamaRequest {}", ollamaRequest);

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

        if (!hasRequiredResponseFields(ollamaResponse)) {
            throw new ProviderException(
                    HttpStatus.BAD_GATEWAY,
                    "PROVIDER_RESPONSE_INVALID",
                    "Ollama returned an invalid response.",
                    null
            );
        }
        log.debug("Received OllamaResponse: {}", ollamaResponse);
        return converter.convertProviderToChatResponse(ollamaResponse);
    }

    private boolean hasRequiredResponseFields(OllamaResponse response) {
        return response != null
                && response.getModel() != null
                && response.getMessage() != null
                && response.getPromptEvalCount() != null
                && response.getEvalCount() != null;
    }
}
