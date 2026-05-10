package com.reach.entity;

import com.reach.enums.Language;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "early_stage_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EarlyStageSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private LoanApplication application;

    @Column(nullable = false)
    private String applicantFullName;

    @Column(nullable = false)
    private String nationalIdNumber;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false, length = 1500)
    private String businessDescription;

    @Column(nullable = false, length = 1000)
    private String valuePropositon;

    @Column(nullable = false, length = 1000)
    private String loanPurpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language preferredLanguage;

    @CreationTimestamp
    private LocalDateTime submittedAt;
}