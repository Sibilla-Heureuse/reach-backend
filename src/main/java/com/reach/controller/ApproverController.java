package com.reach.controller;

import com.reach.dto.request.DecisionRequest;
import com.reach.dto.response.ApiResponse;
import com.reach.entity.ApprovalDecision;
import com.reach.entity.LoanApplication;
import com.reach.entity.User;
import com.reach.repository.UserRepository;
import com.reach.service.ApproverService;
import com.reach.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approver")
@RequiredArgsConstructor
public class ApproverController {

    private final ApproverService approverService;
    private final ReportService reportService;
    private final UserRepository userRepository;

    // ── Get all submitted applications awaiting review ────
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<LoanApplication>>> getPendingApplications() {
        List<LoanApplication> applications = approverService.getPendingApplications();
        return ResponseEntity.ok(ApiResponse.success(
                "Pending applications retrieved", applications));
    }

    // ── Get all applications (all statuses) ───────────────
    @GetMapping("/applications/all")
    public ResponseEntity<ApiResponse<List<LoanApplication>>> getAllApplications() {
        List<LoanApplication> applications = approverService.getAllApplications();
        return ResponseEntity.ok(ApiResponse.success(
                "All applications retrieved", applications));
    }

    // ── Approve an application ────────────────────────────
    @PutMapping("/applications/{id}/approve")
    public ResponseEntity<ApiResponse<ApprovalDecision>> approveApplication(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User approver = getAuthenticatedUser(userDetails);
        ApprovalDecision decision = approverService
                .approveApplication(id, approver.getId(), request.getReason());

        return ResponseEntity.ok(ApiResponse.success(
                "Application approved. Applicant has been notified to visit BRD.",
                decision));
    }

    // ── Reject an application ─────────────────────────────
    @PutMapping("/applications/{id}/reject")
    public ResponseEntity<ApiResponse<ApprovalDecision>> rejectApplication(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User approver = getAuthenticatedUser(userDetails);
        ApprovalDecision decision = approverService
                .rejectApplication(id, approver.getId(), request.getReason());

        return ResponseEntity.ok(ApiResponse.success(
                "Application rejected. Applicant has been notified.", decision));
    }

    // ── Get decisions made by this approver ───────────────
    @GetMapping("/my-decisions")
    public ResponseEntity<ApiResponse<List<ApprovalDecision>>> getMyDecisions(
            @AuthenticationPrincipal UserDetails userDetails) {

        User approver = getAuthenticatedUser(userDetails);
        List<ApprovalDecision> decisions = approverService
                .getApproverDecisions(approver.getId());

        return ResponseEntity.ok(ApiResponse.success("Decisions retrieved", decisions));
    }

    // ── Generate PDF report of approved loans ─────────────
    @PostMapping("/reports/generate")
    public ResponseEntity<byte[]> generateReport(
            @AuthenticationPrincipal UserDetails userDetails) throws Exception {

        User approver = getAuthenticatedUser(userDetails);
        byte[] pdfBytes = reportService.generateApprovedLoansReport(approver);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=REACH_Approved_Loans_Report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    // ── Helper ────────────────────────────────────────────
    private User getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}