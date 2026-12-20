package com.app.llmGateway.config;

import com.app.llmGateway.provider.LLMProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

@Configuration
public class AppConfig {
    @Bean
    public Map<String, LLMProvider> providerMap (LLMProvider ollamaChat) {
        return Map.of("ollama", ollamaChat);
    }

    @Bean
    public RestClient ollamaRestClient(
            @Value("${ollama.connect-timeout}") Duration connectTimeout,
            @Value("${ollama.read-timeout}") Duration readTimeout
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl("http://localhost:11434/api/chat")
                .requestFactory(requestFactory)
                .build();
    }
}
