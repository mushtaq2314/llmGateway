package com.app.llmGateway.provider.tokenCounters;

import com.app.llmGateway.dto.ChatRequest;

public interface InputTokenCounter {
    Integer countInputTokens(ChatRequest chatRequest);
}
