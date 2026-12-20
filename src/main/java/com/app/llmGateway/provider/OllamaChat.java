package com.app.llmGateway.provider;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.utils.OllamaRequestResponseConverter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@AllArgsConstructor
public class OllamaChat implements LLMProvider{

    private final RestClient ollamaRestClient;
    private final OllamaRequestResponseConverter converter;

    @Override
    public ChatResponse generate(ChatRequest chatRequest) {

        OllamaRequest ollamaRequest = converter.convertChatToProviderRequest(chatRequest);
        log.debug("Sending request to Ollama for model {}", chatRequest.getModel());
        OllamaResponse ollamaResponse;
        try {
            ollamaResponse = ollamaRestClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ollamaRequest)
                    .retrieve()
                    .body(OllamaResponse.class);
        } catch (RestClientResponseException e) {
            throw OllamaExceptionMapper.fromResponse(e);
        } catch (ResourceAccessException e) {
            throw OllamaExceptionMapper.fromResourceAccess(e);
        } catch (RestClientException e) {
            throw OllamaExceptionMapper.invalidResponse(e);
        }

        log.debug("Received response from Ollama for model {}", chatRequest.getModel());
        if (!hasRequiredResponseFields(ollamaResponse)) {
            throw OllamaExceptionMapper.invalidResponse(null);
        }
        return converter.convertProviderToChatResponse(ollamaResponse);
    }

    private boolean hasRequiredResponseFields(OllamaResponse response) {
        return response != null
                && response.getModel() != null
                && response.getCreatedAt() != null
                && response.getMessage() != null
                && response.getTotalDuration() != null
                && response.getPromptEvalCount() != null
                && response.getPromptEvalDuration() != null
                && response.getEvalCount() != null
                && response.getEvalDuration() != null;
    }
}
