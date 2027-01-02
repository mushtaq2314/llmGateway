package com.app.llmGateway.provider.dto.gemini.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsageMetadata {
    private Integer promptTokenCount;
    @Builder.Default
    private Integer cachedContentTokenCount = 0;
    private Integer candidatesTokenCount;
    private Integer totalTokenCount;
    private List<PromptTokensDetail> promptTokensDetails;
    private List<PromptTokensDetail> cacheTokensDetails;
    private String serviceTier;
}