package com.app.llmGateway.dto;

import com.app.llmGateway.types.BaseMessage;
import com.app.llmGateway.types.Meta;
import lombok.Builder;
import lombok.Data;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ChatResponse {
    private UUID requestId;
    private String provider;
    private String model;
    private Instant createdAt;
    private BaseMessage message;
    private Meta meta;
}
