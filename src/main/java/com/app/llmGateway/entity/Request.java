package com.app.llmGateway.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Entity
@Table(name = "requests")
public class Request {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID requestId;

    private String application;
    private Integer teamId;
    private Integer userId;
    private String provider;
    private String model;
    private Instant requestTimestamp;
    private Instant responseTimestamp;
    private String status;
    private Double cost;
    private Long totalDurationMs;
    private Integer inputTokens;
    private Long promptEvalDurationMs;
    private Integer outputTokens;
    private Long evalDurationMs;
}
