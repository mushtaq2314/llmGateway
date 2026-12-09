package com.app.llmGateway.provider.dto.ollama;

import com.app.llmGateway.types.BaseMessage;
import com.app.llmGateway.types.BaseOptions;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class OllamaRequest {
    private String model;
    private List<BaseMessage> messages;
    private BaseOptions options;
    private Boolean stream = false;
    private Boolean think;
}