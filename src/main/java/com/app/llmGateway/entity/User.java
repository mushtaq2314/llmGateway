package com.app.llmGateway.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;
    private String firstName;
    private String lastName;
    @Column(nullable = false, unique = true)
    private String userEmail;
    @Builder.Default
    private Long inputTokens = 0L;
    @Builder.Default
    private Long outputTokens = 0L;
    @Builder.Default
    private Double cost = 0.0;

    @ManyToOne
    @JoinColumn(name = "teamId")
    private Team team;
}
