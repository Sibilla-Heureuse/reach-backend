package com.reach.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tax_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    private String tinStatus;

    private BigDecimal annualRevenue;

    private BigDecimal taxPaid;

    private BigDecimal estimatedProfit;

    private int filingConsistencyScore; // 0-100

    private int taxYear;

    @CreationTimestamp
    private LocalDateTime retrievedAt;
}