package com.app.llmGateway.provider.dto.ollama;

import com.app.llmGateway.types.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class OllamaResponse {
    private String model;
    private Instant createdAt;
    private BaseMessage message;
    private Long totalDuration;
    private Integer promptEvalCount;
    private Integer promptEvalCachedCount;
    private Long promptEvalDuration;
    private Integer evalCount;
    private Long evalDuration;
}
