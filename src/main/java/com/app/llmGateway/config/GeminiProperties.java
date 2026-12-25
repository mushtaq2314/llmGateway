package com.app.llmGateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "llm.gateway.llm-provider.gemini")
public class GeminiProperties {
    String apiKey;
    String baseUrl;
    Duration connectTimeout;
    Duration readTimeout;
}
