package com.app.llmGateway.types;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Role {
    @JsonProperty("user")
    USER,

    @JsonProperty("assistant")
    ASSISTANT,

    @JsonProperty("system")
    SYSTEM,

    @JsonProperty("model")
    MODEL
}
