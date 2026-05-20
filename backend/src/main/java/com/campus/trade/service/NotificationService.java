package com.campus.trade.service;

import com.campus.trade.common.Result;

public interface NotificationService {

    Result getNotifications(Long userId, Integer page, Integer size);

    Result getUnreadCount(Long userId);

    Result markAsRead(Long notificationId, Long userId);

    Result markAllAsRead(Long userId);

    void createNotification(Long receiverId, String content, String eventType, Long relatedId);
}
