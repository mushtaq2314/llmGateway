package com.app.llmGateway.provider;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.utils.OllamaRequestResponseConverter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@AllArgsConstructor
public class OllamaChat implements LLMProvider{

    private final RestClient ollamaRestClient;
    private final OllamaRequestResponseConverter converter;

    @Override
    public ChatResponse generate(ChatRequest chatRequest) {

        OllamaRequest ollamaRequest = converter.convertChatToProviderRequest(chatRequest);
        log.info("Built OllamaChatRequest: {}", ollamaRequest);
        OllamaResponse ollamaResponse = ollamaRestClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ollamaRequest)
                .retrieve()
                .body(OllamaResponse.class);

        log.info("Received OllamaChatResponse: {}", ollamaResponse);
        assert ollamaResponse != null;
        return converter.convertProviderToChatResponse(ollamaResponse);
    }
}
