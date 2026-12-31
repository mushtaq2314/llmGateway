package com.app.llmGateway.config;

import com.app.llmGateway.provider.LLMProvider;
import com.app.llmGateway.provider.tokenCounters.InputTokenCounter;
import com.app.llmGateway.types.Provider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RequiredArgsConstructor
@Configuration
public class AppConfig {

    private final OllamaProperties ollamaProperties;
    private final GeminiProperties geminiProperties;

    @Bean
    public Map<Provider, LLMProvider> providerMap (LLMProvider ollamaChat, LLMProvider geminiChat) {
        return Map.of(Provider.ollama, ollamaChat, Provider.google_gemini, geminiChat);
    }

    @Bean
    public Map<Provider, InputTokenCounter> inputTokenCounterMap (InputTokenCounter ollamaInputTokenCounter, InputTokenCounter geminiInputTokenCounter) {
        return Map.of(Provider.ollama, ollamaInputTokenCounter, Provider.google_gemini, geminiInputTokenCounter);
    }

    @Bean
    public RestClient ollamaRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(ollamaProperties.getConnectTimeout());
        requestFactory.setReadTimeout(ollamaProperties.getReadTimeout());

        return RestClient.builder()
                .baseUrl(ollamaProperties.getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public RestClient geminiRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(geminiProperties.getConnectTimeout());
        requestFactory.setReadTimeout(geminiProperties.getReadTimeout());

        return RestClient.builder()
                .baseUrl(geminiProperties.getBaseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("x-goog-api-key", geminiProperties.getApiKey())
                .build();
    }
}
