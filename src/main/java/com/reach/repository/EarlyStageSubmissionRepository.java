package com.reach.repository;

import com.reach.entity.EarlyStageSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EarlyStageSubmissionRepository extends JpaRepository<EarlyStageSubmission, Long> {
    Optional<EarlyStageSubmission> findByApplication_Id(Long applicationId);
}