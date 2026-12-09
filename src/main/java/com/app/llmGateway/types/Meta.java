package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Objects;

@Data
@AllArgsConstructor
public class Meta {
    private Long totalDuration;
    private Integer promptEvalCount;
    private Integer evalCount;
    private Double cost;

    public static Double calculateCost (Integer promptEvalCount, Integer evalCount) {
        return Objects.requireNonNullElse(promptEvalCount, 0)
                + Objects.requireNonNullElse(evalCount, 0) * 0.01;
    }
}