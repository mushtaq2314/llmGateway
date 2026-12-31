package com.app.llmGateway.types;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ThinkingLevel {
    @JsonProperty("THINKING_LEVEL_UNSPECIFIED")
    THINKING_LEVEL_UNSPECIFIED,

    @JsonProperty("MINIMAL")
    MINIMAL,

    @JsonProperty("LOW")
    LOW,

    @JsonProperty("MEDIUM")
    MEDIUM,

    @JsonProperty("HIGH")
    HIGH,

    @JsonProperty("XHIGH")
    XHIGH
}
