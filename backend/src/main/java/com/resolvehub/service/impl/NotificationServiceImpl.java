package com.resolvehub.service.impl;

import com.resolvehub.dto.response.NotificationResponse;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.Notification;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.NotificationType;
import com.resolvehub.exception.ResourceNotFoundException;
import com.resolvehub.exception.UnauthorizedException;
import com.resolvehub.repository.NotificationRepository;
import com.resolvehub.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void sendNotification(User recipient, Complaint complaint, String title, String message, NotificationType type) {
        if (recipient == null) return;

        // Notification deduplication for SLA breach alerts
        if (type == NotificationType.SLA_BREACH && complaint != null) {
            if (notificationRepository.existsByComplaintIdAndType(complaint.getId(), NotificationType.SLA_BREACH)) {
                log.info("SLA breach alert already exists for ticket: {}. Skipping duplicate notification.", complaint.getTicketNumber());
                return;
            }
        }

        Notification notification = Notification.builder()
                .recipient(recipient)
                .complaint(complaint)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications(UUID userId) {
        return notificationRepository.findAllByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to modify this notification");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        List<Notification> unreadList = notificationRepository.findAllByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(n -> !n.getIsRead())
                .peek(n -> n.setIsRead(true))
                .toList();

        if (!unreadList.isEmpty()) {
            notificationRepository.saveAll(unreadList);
        }
    }
}
