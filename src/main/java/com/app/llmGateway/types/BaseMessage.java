package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class BaseMessage {
    private Role role;
    private String content;
    private List<String> images;
}
