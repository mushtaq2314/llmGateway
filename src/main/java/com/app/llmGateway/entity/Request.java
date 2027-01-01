package com.app.llmGateway.entity;

import com.app.llmGateway.dto.ErrorResponse;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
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
    @Column(precision = 18, scale = 8)
    private BigDecimal cost;
    private Long totalDurationMs;
    private Integer inputTokens;
    private Integer cachedInputTokens;
    private Long promptEvalDurationMs;
    private Integer outputTokens;
    private Long evalDurationMs;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ErrorResponse errorResponse;
}
