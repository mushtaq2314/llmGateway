package com.app.llmGateway.provider.tokenCounters.dto.gemini;

import com.app.llmGateway.provider.dto.gemini.types.PromptTokensDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiCountInputTokensResponse {
    private Integer totalTokens;
    private List<PromptTokensDetail> promptTokensDetails;
}
