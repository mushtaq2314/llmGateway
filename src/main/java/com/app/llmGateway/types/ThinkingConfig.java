package com.app.llmGateway.types;

import lombok.Data;

@Data
public class ThinkingConfig {
    Boolean includeThoughts;
    Integer thinkingBudget;
    ThinkingLevel thinkingLevel = ThinkingLevel.THINKING_LEVEL_UNSPECIFIED;
}
