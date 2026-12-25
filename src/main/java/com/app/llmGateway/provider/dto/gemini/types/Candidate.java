package com.app.llmGateway.provider.dto.gemini.types;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Candidate {
    private Integer index;
    private Content content;
    private String finishReason;
}
