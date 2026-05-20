package com.campus.trade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.Result;
import com.campus.trade.entity.Goods;
import com.campus.trade.entity.Report;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.GoodsMapper;
import com.campus.trade.mapper.ReportMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;
    private final GoodsService goodsService;
    private final ReportMapper reportMapper;
    private final TradeOrderMapper tradeOrderMapper;

    @GetMapping("/stats")
    public Result getStats() {
        Result auth = checkAdmin();
        if (auth != null) return auth;

        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingReports", reportMapper.selectCount(
                new LambdaQueryWrapper<Report>().eq(Report::getStatus, "PENDING")));
        stats.put("onSaleGoods", goodsMapper.selectCount(
                new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, "ON_SALE")));
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalOrders", tradeOrderMapper.selectCount(null));
        return Result.success(stats);
    }

    @GetMapping("/goods")
    public Result listGoods(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Result auth = checkAdmin();
        if (auth != null) return auth;

        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Goods::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getTitle, keyword);
        }
        wrapper.orderByDesc(Goods::getCreatedAt);

        Page<Goods> result = goodsMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @PutMapping("/goods/{id}/status")
    public Result updateGoodsStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Result auth = checkAdmin();
        if (auth != null) return auth;

        String status = body.get("status");
        if (status == null || status.isEmpty()) {
            return Result.badRequest("Status required");
        }
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            return Result.error("Goods not found");
        }
        goods.setStatus(status);
        goodsMapper.updateById(goods);
        return Result.success(goods);
    }

    @GetMapping("/users")
    public Result listUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Result auth = checkAdmin();
        if (auth != null) return auth;

        Page<User> pageParam = new Page<>(page, size);
        Page<User> result = userMapper.selectPage(pageParam, new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt));
        for (User user : result.getRecords()) {
            user.setPassword(null);
        }
        return Result.success(result);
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
