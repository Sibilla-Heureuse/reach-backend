package com.reach.service;

import com.reach.dto.request.PathwayARequest;
import com.reach.dto.request.PathwayBRequest;
import com.reach.entity.*;
import com.reach.enums.*;
import com.reach.mock.MockInstitutionalApiService;
import com.reach.repository.*;
import com.reach.scoring.CreditScoringEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final BusinessRepository businessRepository;
    private final TaxRecordRepository taxRecordRepository;
    private final EarlyStageSubmissionRepository earlyStageSubmissionRepository;
    private final ScoringResultRepository scoringResultRepository;
    private final UserRepository userRepository;
    private final MockInstitutionalApiService mockApiService;
    private final CreditScoringEngine scoringEngine;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    // ─────────────────────────────────────────
    // PATHWAY A — Running Businesses
    // ─────────────────────────────────────────
    @Transactional
    public LoanApplication applyPathwayA(PathwayARequest request, Long applicantId) {

        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        // Step 1: Verify TIN with mock RRA
        if (!mockApiService.verifyTin(request.getTinNumber())) {
            throw new RuntimeException(
                    "We could not verify your TIN. Please check your details or contact RRA.");
        }

        // Step 2: Check if business already exists, else create from RDB mock
        Business business = businessRepository
                .findByTinNumber(request.getTinNumber())
                .orElseGet(() -> {
                    var rdbData = mockApiService.getBusinessRegistration(
                            request.getTinNumber());
                    Business newBusiness = Business.builder()
                            .tinNumber(request.getTinNumber())
                            .businessName(request.getBusinessName())
                            .registrationStatus(rdbData.get("registrationStatus"))
                            .sector(rdbData.get("sector"))
                            .complianceStatus(rdbData.get("complianceStatus"))
                            .isVerified(true)
                            .owner(applicant)
                            .build();
                    return businessRepository.save(newBusiness);
                });

        // Step 3: Retrieve tax records from mock RRA
        List<TaxRecord> taxRecords = mockApiService.getTaxRecords(
                request.getTinNumber(), business);
        taxRecordRepository.saveAll(taxRecords);

        // Step 4: Create loan application
        LoanApplication application = LoanApplication.builder()
                .applicant(applicant)
                .business(business)
                .pathway(Pathway.PATHWAY_A)
                .requestedAmount(request.getRequestedAmount())
                .loanPurpose(request.getLoanPurpose())
                .status(ApplicationStatus.SUBMITTED)
                .build();
        loanApplicationRepository.save(application);

        // Step 5: Run scoring engine
        ScoringResult scoringResult = scoringEngine.calculate(application, taxRecords);
        scoringResultRepository.save(scoringResult);

        // Step 6: Notify applicant
        notificationService.sendNotification(
                applicant,
                NotificationType.APPLICATION_RECEIVED,
                "Loan Application Received",
                "Dear " + applicant.getFullName() + ", your loan application has been " +
                        "received and is under review. Your application ID is: " +
                        application.getId() + ". You will be notified of the outcome shortly."
        );

        // Step 7: Notify all loan approvers
        notifyAllApprovers(application);

        // Step 8: Audit log
        auditLogService.log(applicant, "PATHWAY_A_APPLICATION_SUBMITTED",
                "LoanApplication", application.getId(),
                "Application submitted for TIN: " + request.getTinNumber());

        return application;
    }

    // ─────────────────────────────────────────
    // PATHWAY B — Early-Stage Ventures
    // ─────────────────────────────────────────
    @Transactional
    public LoanApplication applyPathwayB(PathwayBRequest request, Long applicantId) {

        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        // Step 1: Create loan application (no TIN, no scoring)
        LoanApplication application = LoanApplication.builder()
                .applicant(applicant)
                .pathway(Pathway.PATHWAY_B)
                .requestedAmount(request.getRequestedAmount())
                .loanPurpose(request.getLoanPurpose())
                .status(ApplicationStatus.SUBMITTED)
                .build();
        loanApplicationRepository.save(application);

        // Step 2: Save early-stage narrative submission
        EarlyStageSubmission submission = EarlyStageSubmission.builder()
                .application(application)
                .applicantFullName(request.getFullName())
                .nationalIdNumber(request.getNationalIdNumber())
                .businessName(request.getBusinessName())
                .businessDescription(request.getBusinessDescription())
                .valuePropositon(request.getValuePropositon())
                .loanPurpose(request.getLoanPurpose())
                .preferredLanguage(request.getPreferredLanguage())
                .build();
        earlyStageSubmissionRepository.save(submission);

        // Step 3: Notify applicant
        notificationService.sendNotification(
                applicant,
                NotificationType.APPLICATION_RECEIVED,
                "Loan Application Received",
                "Dear " + request.getFullName() + ", your application has been received " +
                        "and will be reviewed by our team. Your application ID is: " +
                        application.getId() + ". We will be in touch shortly."
        );

        // Step 4: Notify all loan approvers
        notifyAllApprovers(application);

        // Step 5: Audit log
        auditLogService.log(applicant, "PATHWAY_B_APPLICATION_SUBMITTED",
                "LoanApplication", application.getId(),
                "Early-stage application submitted by: " + request.getFullName());

        return application;
    }

    public LoanApplication getApplication(Long applicationId) {
        return loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    public List<LoanApplication> getAllApplications() {
        return loanApplicationRepository.findAll();
    }

    public List<LoanApplication> getApplicantApplications(Long applicantId) {
        return loanApplicationRepository.findByApplicant_Id(applicantId);
    }

    private void notifyAllApprovers(LoanApplication application) {
        userRepository.findAllByRole(com.reach.enums.Role.LOAN_APPROVER)
                .forEach(approver -> notificationService.sendNotification(
                        approver,
                        NotificationType.APPLICATION_RECEIVED,
                        "New Loan Application Submitted",
                        "A new loan application (ID: " + application.getId() +
                                ") has been submitted via Pathway " +
                                application.getPathway().name() +
                                " and is awaiting your review."
                ));
    }
}