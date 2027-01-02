package com.app.llmGateway.provider.tokenCounters.dto.gemini;

import com.app.llmGateway.provider.dto.gemini.GeminiRequest;
import com.app.llmGateway.provider.dto.gemini.types.Content;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GeminiCountInputTokensRequest {
    private GeminiRequest generateContentRequest;
    private List<Content> contents;
}
