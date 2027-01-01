package com.app.llmGateway.service;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.entity.Request;
import com.app.llmGateway.entity.User;
import com.app.llmGateway.exception.ApiExceptionHandler;
import com.app.llmGateway.exception.QuotaExceededException;
import com.app.llmGateway.exception.UserNotFoundException;
import com.app.llmGateway.provider.LLMProvider;
import com.app.llmGateway.provider.tokenCounters.InputTokenCount;
import com.app.llmGateway.provider.tokenCounters.InputTokenCounter;
import com.app.llmGateway.repository.RequestRepository;
import com.app.llmGateway.repository.UserRepository;
import com.app.llmGateway.types.Meta;
import com.app.llmGateway.types.Provider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {
    private final Map<Provider, LLMProvider> providerMap;
    private final Map<Provider, InputTokenCounter> inputTokenCounterMap;
    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ModelPricingService modelPricingService;

    public ChatResponse process(ChatRequest chatRequest, String userEmail) {
        LLMProvider llmProvider = providerMap.get(chatRequest.getProvider());
        InputTokenCounter inputTokenCounter = inputTokenCounterMap.get(chatRequest.getProvider());

        log.info("Chat requestBuilder received for provider {} and model {}",
                chatRequest.getProvider(), chatRequest.getModel());

        User callingUser = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User does not exist!"));
        Request.RequestBuilder requestBuilder = Request.builder();

        try {

            BigDecimal quotaRemaining = callingUser.getQuotaRemaining();

            if (quotaRemaining.compareTo(BigDecimal.valueOf(0)) == 0) {
                throw new QuotaExceededException(null);
            }

            InputTokenCount inputTokens = inputTokenCounter.countInputTokens(chatRequest);
            BigDecimal inputCostPerMillion = modelPricingService.getInputPricingByProviderAndModelName(chatRequest.getProvider(), chatRequest.getModel());
            BigDecimal cachedInputCostPerMillion = modelPricingService.getCachedInputPricingByProviderAndModelName(chatRequest.getProvider(), chatRequest.getModel());
            BigDecimal inputTokenCost = calculateCost(inputTokens.getInputTokens() - inputTokens.getCachedTokens(), inputCostPerMillion);
            BigDecimal cachedInputTokenCost = calculateCost(inputTokens.getCachedTokens(), cachedInputCostPerMillion);
            BigDecimal inputCost = inputTokenCost.add(cachedInputTokenCost);

            log.info("inputTokens = {} cachedInputTokens = {} inputCostPerMillion = {} inputTokenCost = {} cachedInputTokenCost = {} inputCost = {}",
                    inputTokens.getInputTokens(), inputTokens.getCachedTokens(), inputCostPerMillion, inputTokenCost, cachedInputTokenCost, inputCost);

            if (inputCost.compareTo(quotaRemaining) > 0) {
                callingUser.setCost(callingUser.getCost().add(inputCost));
                callingUser.setQuotaRemaining(BigDecimal.valueOf(0));
                userRepository.save(callingUser);
                throw new QuotaExceededException(null);
            }

            requestBuilder.application("temp")
                    .userId(callingUser.getUserId())
                    .teamId(callingUser.getTeam().getTeamId())
                    .model(chatRequest.getModel())
                    .provider(chatRequest.getProvider().name())
                    .cost(inputCost)
                    .requestTimestamp(Instant.now());
            ChatResponse chatResponse = llmProvider.generate(chatRequest);

            BigDecimal outputCostPerMillion = modelPricingService.getOutputPricingByProviderAndModelName(chatRequest.getProvider(), chatRequest.getModel());
            BigDecimal outputCost = calculateCost(chatResponse.getMeta().getOutputTokens(), outputCostPerMillion);
            log.info("output Cost Calculated: {}", outputCost);

            if (inputCost.compareTo(BigDecimal.valueOf(0)) == 0) {
                inputTokenCost = calculateCost(chatResponse.getMeta().getInputTokens() - chatResponse.getMeta().getCachedInputTokens(), inputCostPerMillion);
                cachedInputTokenCost = calculateCost(chatResponse.getMeta().getCachedInputTokens(), cachedInputCostPerMillion);
                inputCost = inputTokenCost.add(cachedInputTokenCost);
            }

            BigDecimal totalCost = inputCost.add(outputCost);
            log.info("totalCost Calculated: {}", totalCost);

            Meta meta = chatResponse.getMeta();
            meta.setCost(totalCost);
            chatResponse.setMeta(meta);

            requestBuilder.outputTokens(chatResponse.getMeta().getOutputTokens())
                    .evalDurationMs(chatResponse.getMeta().getEvalDurationMs())
                    .responseTimestamp(chatResponse.getCreatedAt())
                    .inputTokens(chatResponse.getMeta().getInputTokens())
                    .cachedInputTokens(chatResponse.getMeta().getCachedInputTokens())
                    .promptEvalDurationMs(chatResponse.getMeta().getPromptEvalDurationMs())
                    .cost(totalCost)
                    .status("success")
                    .totalDurationMs(chatResponse.getMeta().getTotalDurationMs());

            callingUser.setCost(callingUser.getCost().add(totalCost));
            BigDecimal quotaRemainingAfterCost = callingUser.getQuotaRemaining().subtract(totalCost);
            callingUser.setQuotaRemaining(quotaRemainingAfterCost.max(BigDecimal.ZERO));
            callingUser.setInputTokens(callingUser.getInputTokens() + chatResponse.getMeta().getInputTokens());
            callingUser.setOutputTokens(callingUser.getOutputTokens() + chatResponse.getMeta().getOutputTokens());

            userRepository.save(callingUser);

            Request savedRequest = requestRepository.save(requestBuilder.build());
            chatResponse.setRequestId(savedRequest.getRequestId());

            return chatResponse;

        } catch (Exception e) {
            requestBuilder.status("failed")
                .errorResponse(ApiExceptionHandler.determineErrorResponse(e))
                .responseTimestamp(Instant.now());
            requestRepository.save(requestBuilder.build());
            throw e;
        }
    }

    private BigDecimal calculateCost(Integer tokens, BigDecimal costPerMillion) {
        return BigDecimal.valueOf(tokens)
                .multiply(costPerMillion)
                .divide(BigDecimal.valueOf(1_000_000), 12, RoundingMode.HALF_UP);
    }
}