package com.app.llmGateway.provider.dto.gemini;

import com.app.llmGateway.provider.dto.gemini.types.Content;
import com.app.llmGateway.provider.dto.gemini.types.GenerationConfig;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class GeminiRequest {
    private String model;
    private Content systemInstruction;
    private List<Content> contents;
    private GenerationConfig generationConfig;
}
