package com.reach.controller;

import com.reach.dto.response.ApiResponse;
import com.reach.entity.AccessRequest;
import com.reach.entity.AuditLog;
import com.reach.entity.User;
import com.reach.repository.UserRepository;
import com.reach.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;

    // ── Get all users ─────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    // ── Deactivate a user account ─────────────────────────
    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<ApiResponse<User>> deactivateUser(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getAuthenticatedUser(userDetails);
        User deactivated = adminService.deactivateUser(id, admin.getId());
        return ResponseEntity.ok(ApiResponse.success(
                "User account deactivated successfully", deactivated));
    }

    // ── Get all pending access requests ───────────────────
    @GetMapping("/access-requests")
    public ResponseEntity<ApiResponse<List<AccessRequest>>> getPendingAccessRequests() {
        List<AccessRequest> requests = adminService.getPendingAccessRequests();
        return ResponseEntity.ok(ApiResponse.success(
                "Pending access requests retrieved", requests));
    }

    // ── Get all access requests (all statuses) ────────────
    @GetMapping("/access-requests/all")
    public ResponseEntity<ApiResponse<List<AccessRequest>>> getAllAccessRequests() {
        List<AccessRequest> requests = adminService.getAllAccessRequests();
        return ResponseEntity.ok(ApiResponse.success(
                "All access requests retrieved", requests));
    }

    // ── Approve a loan approver access request ────────────
    @PutMapping("/access-requests/{id}/approve")
    public ResponseEntity<ApiResponse<AccessRequest>> approveAccessRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getAuthenticatedUser(userDetails);
        AccessRequest request = adminService.approveAccessRequest(id, admin.getId());
        return ResponseEntity.ok(ApiResponse.success(
                "Access request approved. User role upgraded to Loan Approver.", request));
    }

    // ── Reject a loan approver access request ─────────────
    @PutMapping("/access-requests/{id}/reject")
    public ResponseEntity<ApiResponse<AccessRequest>> rejectAccessRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User admin = getAuthenticatedUser(userDetails);
        AccessRequest request = adminService.rejectAccessRequest(id, admin.getId());
        return ResponseEntity.ok(ApiResponse.success(
                "Access request rejected.", request));
    }

    // ── Get all audit logs ────────────────────────────────
    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {
        List<AuditLog> logs = adminService.getAllAuditLogs();
        return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved", logs));
    }

    // ── Helper ────────────────────────────────────────────
    private User getAuthenticatedUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}