package com.app.llmGateway.provider.tokenCounters;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InputTokenCount {
    private Integer inputTokens;
    private Integer cachedTokens;
}
