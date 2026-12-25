package com.app.llmGateway.utils;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.provider.dto.gemini.GeminiRequest;
import com.app.llmGateway.provider.dto.gemini.GeminiResponse;
import com.app.llmGateway.provider.dto.gemini.types.Content;
import com.app.llmGateway.provider.dto.gemini.types.GenerationConfig;
import com.app.llmGateway.provider.dto.gemini.types.Part;
import com.app.llmGateway.provider.dto.gemini.types.UsageMetadata;
import com.app.llmGateway.types.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GeminiRequestResponseConverter implements RequestResponseConverter<GeminiRequest, GeminiResponse> {

    @Override
    public GeminiRequest convertChatToProviderRequest(ChatRequest chatRequest) {
        List<Content> contents = new ArrayList<>();
        Content systemInstruction = null;

        for (BaseMessage message: chatRequest.getMessages()) {
            Part part = new Part(message.getContent());
            Content content = new Content(message.getRole(), List.of(part));

            if (systemInstruction == null && content.getRole() == Role.SYSTEM) {
                systemInstruction = content;
            } else {
                if (content.getRole() == Role.ASSISTANT) content.setRole(Role.MODEL);
                contents.add(content);
            }
        }

        return GeminiRequest.builder()
                .model("models/" + chatRequest.getModel())
                .generationConfig(determineGenerationConfigFromChatRequest(chatRequest))
                .systemInstruction(systemInstruction)
                .contents(contents)
                .build();
    }

    @Override
    public ChatResponse convertProviderToChatResponse(GeminiResponse providerResponse) {
        UsageMetadata usageMetadata = providerResponse.getUsageMetadata();

        Meta.MetaBuilder metaBuilder = Meta.builder()
                .inputTokens(usageMetadata.getPromptTokenCount())
                .outputTokens(usageMetadata.getCandidatesTokenCount())
                .cost(Meta.calculateCost(usageMetadata.getPromptTokenCount(), usageMetadata.getCandidatesTokenCount()));

        Content content = providerResponse.getCandidates().getFirst().getContent();
        BaseMessage message = BaseMessage.builder()
                .role(content.getRole())
                .content(content.getParts().getFirst().getText())
                .build();

        return ChatResponse.builder()
                .model(providerResponse.getModelVersion())
                .provider(Provider.google_gemini.name())
                .meta(metaBuilder.build())
                .message(message)
                .build();
    }

    private GenerationConfig determineGenerationConfigFromChatRequest(ChatRequest chatRequest) {
        BaseOptions requestOptions = chatRequest.getOptions();

        return GenerationConfig.builder()
                .seed(requestOptions.getSeed())
                .temperature(requestOptions.getTemperature())
                .topK(requestOptions.getTopK())
                .topP(requestOptions.getTopP())
                .maxOutputTokens(requestOptions.getMaxOutputTokens())
                .thinkingConfig(chatRequest.getThinkingConfig())
                .build();
    }
}
