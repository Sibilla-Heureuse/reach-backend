package com.reach.repository;

import com.reach.entity.ApprovalDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalDecisionRepository extends JpaRepository<ApprovalDecision, Long> {
    Optional<ApprovalDecision> findByApplication_Id(Long applicationId);
    List<ApprovalDecision> findByApprover_Id(Long approverId);
}