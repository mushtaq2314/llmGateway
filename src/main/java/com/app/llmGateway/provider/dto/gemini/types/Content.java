package com.app.llmGateway.provider.dto.gemini.types;

import com.app.llmGateway.types.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Content {
    private Role role;
    private List<Part> parts;
}
