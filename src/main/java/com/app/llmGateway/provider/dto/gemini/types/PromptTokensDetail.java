package com.app.llmGateway.provider.dto.gemini.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PromptTokensDetail {
    private String modality = "";
    private Integer tokenCount = 0;
}
