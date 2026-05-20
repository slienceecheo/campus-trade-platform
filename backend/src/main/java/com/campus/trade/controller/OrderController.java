package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.dto.TradeCreateDTO;
import com.campus.trade.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result createOrder(@Valid @RequestBody TradeCreateDTO dto) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return orderService.createOrder(userId, dto);
    }

    @PutMapping("/{id}/confirm")
    public Result confirmOrder(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return orderService.confirmOrder(id, userId);
    }

    @PutMapping("/{id}/cancel")
    public Result cancelOrder(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return orderService.cancelOrder(id, userId);
    }

    @GetMapping("/{id}")
    public Result getOrderDetail(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return orderService.getOrderDetail(id);
    }

    @GetMapping("/my")
    public Result getMyOrders(
            @RequestParam(defaultValue = "BUYER") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return orderService.getMyOrders(userId, page, size, role);
    }
}
