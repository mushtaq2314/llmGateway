package com.app.llmGateway.provider.dto.gemini.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class UsageMetadata {
    private Integer promptTokenCount;
    private Integer candidatesTokenCount;
    private Integer totalTokenCount;
    private List<PromptTokensDetail> promptTokensDetails;
    private String serviceTier;

    @Data
    @AllArgsConstructor
    public static class PromptTokensDetail {
        private Integer tokenCount;
        private String modality;
    }
}