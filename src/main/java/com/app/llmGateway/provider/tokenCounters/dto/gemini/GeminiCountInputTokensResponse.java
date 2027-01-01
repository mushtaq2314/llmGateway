package com.app.llmGateway.provider.tokenCounters.dto.gemini;

import com.app.llmGateway.provider.dto.gemini.types.PromptTokensDetail;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiCountInputTokensResponse {
    private Integer totalTokens;
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer cachedContentTokenCount = 0;
    private List<PromptTokensDetail> promptTokensDetails;
    private List<PromptTokensDetail> cacheTokensDetails;

    public Integer getCachedContentTokenCount() {
        return cachedContentTokenCount == null ? 0 : cachedContentTokenCount;
    }
}
