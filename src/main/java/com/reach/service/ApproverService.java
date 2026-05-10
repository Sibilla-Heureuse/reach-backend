package com.reach.service;

import com.reach.entity.*;
import com.reach.enums.ApplicationStatus;
import com.reach.enums.NotificationType;
import com.reach.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApproverService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final ApprovalDecisionRepository approvalDecisionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public List<LoanApplication> getPendingApplications() {
        return loanApplicationRepository
                .findByStatusOrderBySubmittedAtDesc(ApplicationStatus.SUBMITTED);
    }

    public List<LoanApplication> getAllApplications() {
        return loanApplicationRepository.findAll();
    }

    @Transactional
    public ApprovalDecision approveApplication(Long applicationId,
                                               Long approverId, String reason) {
        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        // Update application status
        application.setStatus(ApplicationStatus.APPROVED);
        loanApplicationRepository.save(application);

        // Save decision
        ApprovalDecision decision = ApprovalDecision.builder()
                .application(application)
                .approver(approver)
                .decision(ApplicationStatus.APPROVED)
                .reason(reason)
                .build();
        approvalDecisionRepository.save(decision);

        // Notify applicant
        notificationService.sendNotification(
                application.getApplicant(),
                NotificationType.APPLICATION_APPROVED,
                "Your Loan Application Has Been Approved",
                "Congratulations " + application.getApplicant().getFullName() +
                        "! Your loan application (ID: " + applicationId + ") has been approved. " +
                        "Please visit the nearest BRD branch with your National ID to " +
                        "collect your funds. Note: " + reason
        );

        auditLogService.log(approver, "APPLICATION_APPROVED",
                "LoanApplication", applicationId,
                "Approved by: " + approver.getFullName());

        return decision;
    }

    @Transactional
    public ApprovalDecision rejectApplication(Long applicationId,
                                              Long approverId, String reason) {
        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        // Update application status
        application.setStatus(ApplicationStatus.REJECTED);
        loanApplicationRepository.save(application);

        // Save decision
        ApprovalDecision decision = ApprovalDecision.builder()
                .application(application)
                .approver(approver)
                .decision(ApplicationStatus.REJECTED)
                .reason(reason)
                .build();
        approvalDecisionRepository.save(decision);

        // Notify applicant
        notificationService.sendNotification(
                application.getApplicant(),
                NotificationType.APPLICATION_REJECTED,
                "Update on Your Loan Application",
                "Dear " + application.getApplicant().getFullName() +
                        ", we regret to inform you that your loan application (ID: " +
                        applicationId + ") was not approved at this time. Reason: " +
                        reason + ". You may contact BRD for further guidance."
        );

        auditLogService.log(approver, "APPLICATION_REJECTED",
                "LoanApplication", applicationId,
                "Rejected by: " + approver.getFullName() + ". Reason: " + reason);

        return decision;
    }

    public List<ApprovalDecision> getApproverDecisions(Long approverId) {
        return approvalDecisionRepository.findByApprover_Id(approverId);
    }
}