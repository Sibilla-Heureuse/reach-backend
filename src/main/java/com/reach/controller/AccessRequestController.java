package com.reach.controller;

import com.reach.dto.response.ApiResponse;
import com.reach.entity.AccessRequest;
import com.reach.entity.User;
import com.reach.enums.AccessRequestStatus;
import com.reach.enums.NotificationType;
import com.reach.repository.AccessRequestRepository;
import com.reach.repository.UserRepository;
import com.reach.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/access-requests")
@RequiredArgsConstructor
public class AccessRequestController {

    private final AccessRequestRepository accessRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // ── Submit access request to become a loan approver ───
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<AccessRequest>> submitAccessRequest(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {

        User requester = getAuthenticatedUser(userDetails);
        String reason = body.get("reason");

        if (reason == null || reason.isBlank()) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Please provide a reason for your access request."));
        }

        AccessRequest request = AccessRequest.builder()
                .requester(requester)
                .reason(reason)
                .status(AccessRequestStatus.PENDING)
                .build();

        accessRequestRepository.save(request);

        // Notify all system admins
        userRepository.findAllByRole(com.reach.enums.Role.SYSTEM_ADMIN)
                .forEach(admin -> notificationService.sendNotification(
                        admin,
                        NotificationType.ACCESS_REQUEST_RECEIVED,
                        "New Loan Approver Access Request",
                        "A new access request has been submitted by " +
                                requester.getFullName() + " (" + requester.getEmail() + "). " +
                                "Reason: " + reason + ". Please review it in the admin dashboard."
                ));

        return ResponseEntity.ok(ApiResponse.success(
                "Access request submitted. The system admin will review it shortly.",
                request));
    }

    // ── Get access requests submitted by logged-in user ───
    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse<List<AccessRequest>>> getMyRequests(
            @AuthenticationPrincipal UserDetails userDetails) {

        User requester = getAuthenticatedUser(userDetails);
        List<AccessRequest> requests = accessRequestRepository
                .findByRequester_Id(requester.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Your access requests retrieved", requests));
    }

    // ── Helper ────────────────────────────────────────────
    private User getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}