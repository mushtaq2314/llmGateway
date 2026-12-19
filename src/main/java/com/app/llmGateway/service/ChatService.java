package com.app.llmGateway.service;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.entity.Request;
import com.app.llmGateway.provider.LLMProvider;
import com.app.llmGateway.repository.RequestRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class ChatService {
    private Map<String, LLMProvider> providerMap;
    private RequestRepository requestRepository;

    public ChatResponse process(ChatRequest chatRequest) {
        LLMProvider llmProvider = providerMap.get(chatRequest.getProvider().name());
        log.info("Chat request for {} received: {}", llmProvider.getClass(), chatRequest);

        Request.RequestBuilder request = Request.builder()
                .application("temp")
                .team("temp")
                .model(chatRequest.getModel())
                .provider(chatRequest.getProvider().name())
                .status("Success")
                .requestTimestamp(Instant.now());

        ChatResponse chatResponse = llmProvider.generate(chatRequest);

        request.outputTokens(chatResponse.getMeta().getOutputTokens())
                .evalDurationMs(chatResponse.getMeta().getEvalDurationMs())
                .responseTimestamp(chatResponse.getCreatedAt())
                .inputTokens(chatResponse.getMeta().getInputTokens())
                .promptEvalDurationMs(chatResponse.getMeta().getPromptEvalDurationMs())
                .cost(chatResponse.getMeta().getCost())
                .totalDurationMs(chatResponse.getMeta().getTotalDurationMs());

        Request savedRequest = requestRepository.save(request.build());
        chatResponse.setRequestId(savedRequest.getRequestId());
        return chatResponse;
    }
}
// 1. Validate request

// 2. Identify provider

// 3. Get provider implementation

// 4. Call provider

// 5. Process response

// 6. Record request metadata

// 7. Return response