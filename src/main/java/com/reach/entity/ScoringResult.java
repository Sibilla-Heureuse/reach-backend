package com.reach.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "scoring_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoringResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private LoanApplication application;

    private BigDecimal estimatedNetIncome;

    private BigDecimal repaymentCapacity;

    private BigDecimal maximumEligibleAmount;

    private int creditScore; // 0-100

    private String scoringNotes;

    @CreationTimestamp
    private LocalDateTime calculatedAt;
}