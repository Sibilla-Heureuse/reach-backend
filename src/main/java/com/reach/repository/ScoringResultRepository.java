package com.reach.repository;

import com.reach.entity.ScoringResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScoringResultRepository extends JpaRepository<ScoringResult, Long> {
    Optional<ScoringResult> findByApplication_Id(Long applicationId);
}