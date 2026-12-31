package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class BaseOptions {
    private Integer seed;
    private Double temperature;
    private Integer topK;
    private Double topP;
    private Double minP;
    private List<String> stop;
    private Integer numCtx;
    private Integer numPredict;
    private Integer maxOutputTokens;
}
