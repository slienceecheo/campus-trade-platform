package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.Result;
import com.campus.trade.entity.Notification;
import com.campus.trade.mapper.NotificationMapper;
import com.campus.trade.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public Result getNotifications(Long userId, Integer page, Integer size) {
        Page<Notification> pageParam = new Page<>(page, size);
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId)
                .orderByDesc("created_at");
        Page<Notification> result = notificationMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @Override
    public Result getUnreadCount(Long userId) {
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId)
                .eq("is_read", 0);
        Long count = notificationMapper.selectCount(wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        return Result.success(data);
    }

    @Override
    public Result markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            return Result.error("通知不存在");
        }
        if (!notification.getReceiverId().equals(userId)) {
            return Result.error("无权操作此通知");
        }
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
        return Result.success();
    }

    @Override
    public Result markAllAsRead(Long userId) {
        Notification notification = new Notification();
        notification.setIsRead(1);
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId)
                .eq("is_read", 0);
        notificationMapper.update(notification, wrapper);
        return Result.success();
    }

    @Override
    public void createNotification(Long receiverId, String content, String eventType, Long relatedId) {
        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setEventType(eventType);
        notification.setRelatedId(relatedId);
        notificationMapper.insert(notification);
    }
}
