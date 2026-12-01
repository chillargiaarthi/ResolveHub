package com.resolvehub.service;

import com.resolvehub.dto.response.NotificationResponse;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.NotificationType;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    void sendNotification(User recipient, Complaint complaint, String title, String message, NotificationType type);
    List<NotificationResponse> getUserNotifications(UUID userId);
    long getUnreadCount(UUID userId);
    void markAsRead(Long notificationId, UUID userId);
    void markAllAsRead(UUID userId);
}
