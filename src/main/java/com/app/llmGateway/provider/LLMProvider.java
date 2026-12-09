package com.app.llmGateway.provider;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;

public interface LLMProvider {
    ChatResponse generate(ChatRequest chatRequest);
}
