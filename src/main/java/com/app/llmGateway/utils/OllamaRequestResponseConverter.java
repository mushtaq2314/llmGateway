package com.app.llmGateway.utils;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.provider.dto.ollama.OllamaRequest;
import com.app.llmGateway.provider.dto.ollama.OllamaResponse;
import com.app.llmGateway.types.Meta;
import com.app.llmGateway.types.Provider;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OllamaRequestResponseConverter implements RequestResponseConverter<OllamaRequest, OllamaResponse> {

    @Override
    public OllamaRequest convertChatToProviderRequest(ChatRequest chatRequest) {
        return OllamaRequest.builder()
                .model(chatRequest.getModel())
                .messages(chatRequest.getMessages())
                .options(chatRequest.getOptions())
                .stream(chatRequest.getStream())
                .think(chatRequest.getThinkingConfig() != null && chatRequest.getThinkingConfig().getIncludeThoughts())
                .build();
    }

    @Override
    public ChatResponse convertProviderToChatResponse(OllamaResponse ollamaResponse) {

        Meta.MetaBuilder meta = Meta.builder()
                .inputTokens(ollamaResponse.getPromptEvalCount())
                .outputTokens(ollamaResponse.getEvalCount())
                .promptEvalDurationMs(Meta.convertNsToMs(ollamaResponse.getPromptEvalDuration()))
                .evalDurationMs(Meta.convertNsToMs(ollamaResponse.getEvalDuration()))
                .totalDurationMs(Meta.convertNsToMs(ollamaResponse.getTotalDuration()))
                .cost(Meta.calculateCost(ollamaResponse.getPromptEvalCount(), ollamaResponse.getEvalCount()));

        return ChatResponse.builder()
            .provider(Provider.ollama.name())
            .model(ollamaResponse.getModel())
            .createdAt(ollamaResponse.getCreatedAt() != null ? ollamaResponse.getCreatedAt() : Instant.now())
            .message(ollamaResponse.getMessage())
            .meta(meta.build())
            .build();
    }
}
