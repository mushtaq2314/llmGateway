package com.app.llmGateway.utils;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.types.Meta;
import com.app.llmGateway.types.Provider;
import org.springframework.stereotype.Component;

@Component
public class OllamaRequestResponseConverter implements RequestResponseConverter<OllamaRequest, OllamaResponse> {

    @Override
    public OllamaRequest convertChatToProviderRequest(ChatRequest chatRequest) {
        return OllamaRequest.builder()
                .model(chatRequest.getModel())
                .messages(chatRequest.getMessages())
                .options(chatRequest.getOptions())
                .stream(chatRequest.getStream())
                .think(chatRequest.getThink())
                .build();
    }

    @Override
    public ChatResponse convertProviderToChatResponse(OllamaResponse ollamaResponse) {
        return ChatResponse.builder()
            .provider(Provider.ollama.name())
            .model(ollamaResponse.getModel())
            .createdAt(ollamaResponse.getCreatedAt())
            .message(ollamaResponse.getMessage())
            .meta(new Meta(ollamaResponse.getTotalDuration(), ollamaResponse.getPromptEvalCount(), ollamaResponse.getEvalCount(),
            Meta.calculateCost(ollamaResponse.getPromptEvalCount(), ollamaResponse.getEvalCount())))
            .build();
    }
}
