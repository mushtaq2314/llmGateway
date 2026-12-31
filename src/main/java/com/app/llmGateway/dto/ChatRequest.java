package com.app.llmGateway.dto;

import com.app.llmGateway.types.BaseMessage;
import com.app.llmGateway.types.BaseOptions;
import com.app.llmGateway.types.Provider;
import com.app.llmGateway.types.ThinkingConfig;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ChatRequest {
    @NotNull
    private Provider provider;
    @NotBlank
    private String model;
    @NotEmpty
    private List<BaseMessage> messages;
    private BaseOptions options;
    private Boolean stream;
    private ThinkingConfig thinkingConfig;
}
