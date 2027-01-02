package com.app.llmGateway.provider.tokenCounters;

import com.app.llmGateway.dto.ChatRequest;

public interface InputTokenCounter {
    InputTokenCount countInputTokens(ChatRequest chatRequest);
}
