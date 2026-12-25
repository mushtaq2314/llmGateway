package com.app.llmGateway.provider.dto.gemini;

import com.app.llmGateway.provider.dto.gemini.types.Candidate;
import com.app.llmGateway.provider.dto.gemini.types.UsageMetadata;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class GeminiResponse {
    private List<Candidate> candidates;
    private UsageMetadata usageMetadata;
    private String modelVersion;
    private String responseId;
}
