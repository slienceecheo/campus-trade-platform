package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/list")
    public Result getNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return notificationService.getNotifications(userId, page, size);
    }

    @GetMapping("/unread-count")
    public Result getUnreadCount() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return notificationService.getUnreadCount(userId);
    }

    @PutMapping("/{id}/read")
    public Result markAsRead(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return notificationService.markAsRead(id, userId);
    }

    @PutMapping("/read-all")
    public Result markAllAsRead() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return notificationService.markAllAsRead(userId);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }
}
