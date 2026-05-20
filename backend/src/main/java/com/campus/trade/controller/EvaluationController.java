package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.dto.EvaluationDTO;
import com.campus.trade.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluation")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/submit")
    public Result submitEvaluation(@Valid @RequestBody EvaluationDTO dto) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return evaluationService.submitEvaluation(userId, dto);
    }

    @GetMapping("/my")
    public Result getMyEvaluations() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        return evaluationService.getMyEvaluations(userId);
    }

    @GetMapping("/order/{orderId}")
    public Result getOrderEvaluation(@PathVariable Long orderId) {
        return evaluationService.getOrderEvaluation(orderId);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }
}
