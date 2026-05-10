package com.reach.repository;

import com.reach.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipient_IdOrderByCreatedAtDesc(Long recipientId);
    List<Notification> findByRecipient_IdAndIsRead(Long recipientId, boolean isRead);
    long countByRecipient_IdAndIsRead(Long recipientId, boolean isRead);
}