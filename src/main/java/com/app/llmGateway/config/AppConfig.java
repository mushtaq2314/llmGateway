package com.app.llmGateway.config;

import com.app.llmGateway.provider.LLMProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Configuration
public class AppConfig {
    @Bean
    public Map<String, LLMProvider> providerMap (LLMProvider ollamaChat) {
        return Map.of("ollama", ollamaChat);
    }

    @Bean
    public RestClient ollamaRestClient () {
        return RestClient.builder()
                .baseUrl("http://localhost:11434/api/chat")
                .build();
    }
}
