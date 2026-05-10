package com.reach.service;

import com.reach.entity.AuditLog;
import com.reach.entity.User;
import com.reach.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(User user, String action, String affectedEntity,
                    Long affectedEntityId, String details) {
        AuditLog log = AuditLog.builder()
                .user(user)
                .action(action)
                .affectedEntity(affectedEntity)
                .affectedEntityId(affectedEntityId)
                .details(details)
                .build();
        auditLogRepository.save(log);
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    public List<AuditLog> getUserLogs(Long userId) {
        return auditLogRepository.findByUser_Id(userId);
    }
}