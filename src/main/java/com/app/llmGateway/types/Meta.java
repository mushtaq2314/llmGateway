package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
public class Meta {
    private Long totalDurationMs;
    private Integer inputTokens;
    private Long promptEvalDurationMs;
    private Integer outputTokens;
    private Long evalDurationMs;
    private Double cost;

    public static Double calculateCost (Integer promptEvalCount, Integer evalCount) {
        return (double) ((Objects.requireNonNullElse(promptEvalCount, 0)
                        + Objects.requireNonNullElse(evalCount, 0)) / 1_000_000);
    }

    public static Long convertNsToMs (Long duration) {
        return duration/1_000_000;
    }
}