package com.reach.repository;

import com.reach.entity.LoanApplication;
import com.reach.enums.ApplicationStatus;
import com.reach.enums.Pathway;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByApplicant_Id(Long applicantId);
    List<LoanApplication> findByStatus(ApplicationStatus status);
    List<LoanApplication> findByPathway(Pathway pathway);
    List<LoanApplication> findByStatusOrderBySubmittedAtDesc(ApplicationStatus status);
}