package com.app.llmGateway.provider;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.exception.ProviderException;
import com.app.llmGateway.provider.dto.gemini.GeminiErrorResponse;
import com.app.llmGateway.provider.dto.gemini.GeminiRequest;
import com.app.llmGateway.provider.dto.gemini.GeminiResponse;
import com.app.llmGateway.utils.GeminiRequestResponseConverter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@AllArgsConstructor
public class GeminiChat implements LLMProvider {
    private final RestClient geminiRestClient;
    private final GeminiRequestResponseConverter converter;
    private final ObjectMapper objectMapper;

    @Override
    public ChatResponse generate(ChatRequest chatRequest) {
        GeminiRequest geminiRequest = converter.convertChatToProviderRequest(chatRequest);

        log.debug("Generated GeminiRequest: {}", geminiRequest.toString());

        GeminiResponse geminiResponse;
        try {
            geminiResponse = geminiRestClient.post()
                    .uri("/v1/" + geminiRequest.getModel() + ":generateContent")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(geminiRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        GeminiErrorResponse geminiErrorResponse = objectMapper.readValue(response.getBody(), GeminiErrorResponse.class);

                        throw new ProviderException(HttpStatus.valueOf(geminiErrorResponse.getError().getCode()),
                                geminiErrorResponse.getError().getStatus(), geminiErrorResponse.getError().getMessage(), null);
                    })
                    .body(GeminiResponse.class);
        } catch (ResourceAccessException e) {
            throw new ProviderException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "GOOGLE_GEMINI_UNAVAILABLE",
                    "Unable to connect to Google Gemini.", e);
        }

        assert geminiResponse != null;
        log.debug("Received GeminiResponse: {}", geminiResponse);
        return converter.convertProviderToChatResponse(geminiResponse);
    }
}
