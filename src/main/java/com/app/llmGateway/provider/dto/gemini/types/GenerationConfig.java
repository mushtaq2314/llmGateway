package com.app.llmGateway.provider.dto.gemini.types;

import com.app.llmGateway.types.ThinkingConfig;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GenerationConfig {
    private Double temperature;
    private Integer maxOutputTokens;
    private ThinkingConfig thinkingConfig;
    private Double topP;
    private Integer topK;
    private Integer seed;
}
