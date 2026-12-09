package com.app.llmGateway.types;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class BaseMessage {
    private Role role;
    private String content;
    private List<String> images;
}
