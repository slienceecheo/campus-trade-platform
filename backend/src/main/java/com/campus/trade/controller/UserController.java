package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.entity.User;
import com.campus.trade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Result getUserInfo() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userService.getUserInfo(userId);
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody User updateData) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userService.updateProfile(userId, updateData);
    }

    @PutMapping("/password")
    public Result changePassword(@RequestBody Map<String, String> body) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        return userService.changePassword(userId, oldPassword, newPassword);
    }
}
