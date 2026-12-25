package com.app.llmGateway.service;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.entity.Request;
import com.app.llmGateway.entity.User;
import com.app.llmGateway.exception.UserNotFoundException;
import com.app.llmGateway.provider.LLMProvider;
import com.app.llmGateway.repository.RequestRepository;
import com.app.llmGateway.repository.UserRepository;
import com.app.llmGateway.types.Provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class ChatService {
    private Map<Provider, LLMProvider> providerMap;
    private RequestRepository requestRepository;
    private UserRepository userRepository;

    public ChatResponse process(ChatRequest chatRequest, String userEmail) {
        LLMProvider llmProvider = providerMap.get(chatRequest.getProvider());
        log.info("Chat request received for provider {} and model {}",
                chatRequest.getProvider(), chatRequest.getModel());

        User callingUser = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User does not exist!"));

        Request.RequestBuilder request = Request.builder()
                .application("temp")
                .userId(callingUser.getUserId())
                .teamId(callingUser.getTeam().getTeamId())
                .model(chatRequest.getModel())
                .provider(chatRequest.getProvider().name())
                .requestTimestamp(Instant.now());
        try {
            ChatResponse chatResponse = llmProvider.generate(chatRequest);
            request.outputTokens(chatResponse.getMeta().getOutputTokens())
                    .evalDurationMs(chatResponse.getMeta().getEvalDurationMs())
                    .responseTimestamp(chatResponse.getCreatedAt())
                    .inputTokens(chatResponse.getMeta().getInputTokens())
                    .promptEvalDurationMs(chatResponse.getMeta().getPromptEvalDurationMs())
                    .cost(chatResponse.getMeta().getCost())
                    .status("success")
                    .totalDurationMs(chatResponse.getMeta().getTotalDurationMs());

            callingUser.setCost(callingUser.getCost() + chatResponse.getMeta().getCost());
            callingUser.setInputTokens(callingUser.getInputTokens() + chatResponse.getMeta().getInputTokens());
            callingUser.setOutputTokens(callingUser.getOutputTokens() + chatResponse.getMeta().getOutputTokens());

            userRepository.save(callingUser);

            Request savedRequest = requestRepository.save(request.build());
            chatResponse.setRequestId(savedRequest.getRequestId());

            return chatResponse;

        } catch (Exception e) {
            request.status("failed");
            request.responseTimestamp(Instant.now());
            requestRepository.save(request.build());
            throw e;
        }
    }
}
// 1. Validate request

// 2. Identify provider

// 3. Get provider implementation

// 4. Call provider

// 5. Process response

// 6. Record request metadata

// 7. Return response