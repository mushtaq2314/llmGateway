package com.app.llmGateway.entity;

import com.app.llmGateway.types.Provider;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "model_pricing",
    indexes = {
        @Index(
            name = "idx_model_pricing_lookup",
            columnList = "provider, model_name, active"
        )
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Provider provider;

    @Column(name = "model_name", nullable = false,
            length = 150)
    private String modelName;

    @Column(
        name = "input_cost_per_million",
        precision = 18,
        scale = 8,
        nullable = false
    )
    private BigDecimal inputCostPerMillion;

    @Column(
        name = "output_cost_per_million",
        precision = 18,
        scale = 8,
        nullable = false
    )
    private BigDecimal outputCostPerMillion;

    @Column(
        name = "cached_input_cost_per_million",
        precision = 18,
        scale = 8
    )
    private BigDecimal cachedInputCostPerMillion;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "is_preview")
    private boolean preview;

    @Column(nullable = false)
    private boolean active;

    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}