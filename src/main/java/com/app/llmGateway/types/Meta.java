package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
public class Meta {
    private Long totalDurationMs;
    private Integer inputTokens;
    private Integer cachedInputTokens;
    private Long promptEvalDurationMs;
    private Integer outputTokens;
    private Long evalDurationMs;
    private BigDecimal cost;

    public static Long convertNsToMs (Long duration) {
        return duration/1_000_000;
    }
}