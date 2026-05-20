package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.dto.ReportDTO;
import com.campus.trade.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/submit")
    public Result submitReport(@Valid @RequestBody ReportDTO dto) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return reportService.submitReport(userId, dto);
    }

    @GetMapping("/list")
    public Result getReportList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Result adminCheck = checkAdmin();
        if (adminCheck != null) {
            return adminCheck;
        }
        return reportService.getReportList(page, size, status);
    }

    @GetMapping("/{id}")
    public Result getReportDetail(@PathVariable Long id) {
        return reportService.getReportDetail(id);
    }

    @PutMapping("/{id}/handle")
    public Result handleReport(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Result adminCheck = checkAdmin();
        if (adminCheck != null) {
            return adminCheck;
        }
        Long adminId = getCurrentUserId();
        boolean approved = (boolean) body.getOrDefault("approved", false);
        String result = (String) body.getOrDefault("result", "");
        return reportService.handleReport(id, approved, result, adminId);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }

    private Result checkAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals)) {
            return null;
        }
        return Result.forbidden("需要管理员权限");
    }
}
