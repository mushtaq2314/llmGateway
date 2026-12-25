package com.app.llmGateway.types;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Provider {
    @JsonProperty("ollama")
    ollama,

    @JsonProperty("google_gemini")
    google_gemini
}
