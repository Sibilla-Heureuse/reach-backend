package com.reach.controller;

import com.reach.dto.request.PathwayARequest;
import com.reach.dto.request.PathwayBRequest;
import com.reach.dto.response.ApiResponse;
import com.reach.entity.LoanApplication;
import com.reach.entity.User;
import com.reach.repository.UserRepository;
import com.reach.service.LoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;
    private final UserRepository userRepository;

    // ── Pathway A — Running businesses ────────────────────
    @PostMapping("/apply/pathway-a")
    public ResponseEntity<ApiResponse<LoanApplication>> applyPathwayA(
            @Valid @RequestBody PathwayARequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User applicant = getAuthenticatedUser(userDetails);
        LoanApplication application = loanApplicationService
                .applyPathwayA(request, applicant.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Application submitted successfully. Verification complete.", application));
    }

    // ── Pathway B — Early-stage ventures ─────────────────
    @PostMapping("/apply/pathway-b")
    public ResponseEntity<ApiResponse<LoanApplication>> applyPathwayB(
            @Valid @RequestBody PathwayBRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User applicant = getAuthenticatedUser(userDetails);
        LoanApplication application = loanApplicationService
                .applyPathwayB(request, applicant.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Application submitted. It will be reviewed by our team shortly.",
                application));
    }

    // ── Get single application ────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanApplication>> getApplication(
            @PathVariable Long id) {
        LoanApplication application = loanApplicationService.getApplication(id);
        return ResponseEntity.ok(ApiResponse.success("Application retrieved", application));
    }

    // ── Get all applications for the logged-in applicant ──
    @GetMapping("/my-applications")
    public ResponseEntity<ApiResponse<List<LoanApplication>>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {

        User applicant = getAuthenticatedUser(userDetails);
        List<LoanApplication> applications = loanApplicationService
                .getApplicantApplications(applicant.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Applications retrieved", applications));
    }

    // ── Helper: get full User from authenticated UserDetails ─
    private User getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}