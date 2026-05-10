package com.reach.service;

import com.reach.entity.Notification;
import com.reach.entity.User;
import com.reach.enums.NotificationType;
import com.reach.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    public Notification sendNotification(User recipient, NotificationType type,
                                         String subject, String message) {
        // Save in-platform notification
        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .subject(subject)
                .message(message)
                .isRead(false)
                .emailSent(false)
                .build();

        notificationRepository.save(notification);

        // Send email
        boolean emailSent = sendEmail(recipient.getEmail(), subject, message);
        notification.setEmailSent(emailSent);
        notificationRepository.save(notification);

        return notification;
    }

    private boolean sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(to);
            mail.setSubject("[REACH] " + subject);
            mail.setText(body);
            mailSender.send(mail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByRecipient_IdOrderByCreatedAtDesc(userId);
    }

    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByRecipient_IdAndIsRead(userId, false);
    }
}