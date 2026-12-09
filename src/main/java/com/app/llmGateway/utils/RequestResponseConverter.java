package com.app.llmGateway.utils;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;

public interface RequestResponseConverter<PR, O> {
    PR convertChatToProviderRequest(ChatRequest chatRequest);
    ChatResponse convertProviderToChatResponse(O providerResponse);
}
