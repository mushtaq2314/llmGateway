package com.app.llmGateway.controller;

import com.app.llmGateway.dto.ChatRequest;
import com.app.llmGateway.dto.ChatResponse;
import com.app.llmGateway.dto.ErrorResponse;
import com.app.llmGateway.service.ChatService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/chat")
@AllArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<?> chat(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChatRequest chatRequest) {
        String userEmail = jwt.getClaimAsString("email");
        ChatResponse chatResponse = chatService.process(chatRequest, userEmail);
        return ResponseEntity.status(HttpStatus.OK.value()).body(chatResponse);
    }
}
