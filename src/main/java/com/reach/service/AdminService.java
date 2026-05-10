package com.reach.service;

import com.reach.entity.AccessRequest;
import com.reach.entity.AuditLog;
import com.reach.entity.User;
import com.reach.enums.AccessRequestStatus;
import com.reach.enums.NotificationType;
import com.reach.enums.Role;
import com.reach.repository.AccessRequestRepository;
import com.reach.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final AccessRequestRepository accessRequestRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User deactivateUser(Long userId, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        user.setActive(false);
        userRepository.save(user);

        auditLogService.log(admin, "USER_DEACTIVATED", "User", userId,
                "Deactivated by admin: " + admin.getFullName());

        return user;
    }

    public List<AccessRequest> getPendingAccessRequests() {
        return accessRequestRepository.findByStatus(AccessRequestStatus.PENDING);
    }

    public List<AccessRequest> getAllAccessRequests() {
        return accessRequestRepository.findAll();
    }

    @Transactional
    public AccessRequest approveAccessRequest(Long requestId, Long adminId) {
        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Access request not found"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        request.setStatus(AccessRequestStatus.APPROVED);
        accessRequestRepository.save(request);

        // Upgrade user role to LOAN_APPROVER
        User requester = request.getRequester();
        requester.setRole(Role.LOAN_APPROVER);
        userRepository.save(requester);

        // Notify requester
        notificationService.sendNotification(
                requester,
                NotificationType.ACCESS_REQUEST_APPROVED,
                "Access Request Approved",
                "Dear " + requester.getFullName() +
                        ", your request for Loan Approver access has been approved. " +
                        "You can now log in and access your approver dashboard."
        );

        auditLogService.log(admin, "ACCESS_REQUEST_APPROVED", "AccessRequest",
                requestId, "Approved by: " + admin.getFullName());

        return request;
    }

    @Transactional
    public AccessRequest rejectAccessRequest(Long requestId, Long adminId) {
        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Access request not found"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        request.setStatus(AccessRequestStatus.REJECTED);
        accessRequestRepository.save(request);

        notificationService.sendNotification(
                request.getRequester(),
                NotificationType.ACCESS_REQUEST_REJECTED,
                "Access Request Update",
                "Dear " + request.getRequester().getFullName() +
                        ", your request for Loan Approver access was not approved at this time. " +
                        "Please contact the system administrator for more information."
        );

        auditLogService.log(admin, "ACCESS_REQUEST_REJECTED", "AccessRequest",
                requestId, "Rejected by: " + admin.getFullName());

        return request;
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditLogService.getAllLogs();
    }
}