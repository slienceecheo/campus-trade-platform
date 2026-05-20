package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.dto.GoodsPublishDTO;
import com.campus.trade.dto.GoodsSearchDTO;
import com.campus.trade.service.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @GetMapping("/list")
    public Result getGoodsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category) {
        return goodsService.getGoodsList(page, size, category);
    }

    @GetMapping("/search")
    public Result searchGoods(GoodsSearchDTO dto) {
        return goodsService.searchGoods(dto);
    }

    @GetMapping("/detail/{id}")
    public Result getGoodsDetail(@PathVariable Long id) {
        return goodsService.getGoodsDetail(id);
    }

    @PostMapping("/publish")
    public Result publishGoods(@Valid @RequestBody GoodsPublishDTO dto) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("Not logged in");
        }
        return goodsService.publishGoods(dto, userId);
    }

    @PostMapping("/upload")
    public Result uploadImages(@RequestParam("files") MultipartFile[] files) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("Not logged in");
        }
        return goodsService.uploadImages(files);
    }

    @GetMapping("/my")
    public Result getMyGoods(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("Not logged in");
        }
        return goodsService.getMyGoods(userId, page, size);
    }

    @PutMapping("/{id}/status")
    public Result updateGoodsStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("Not logged in");
        }
        return goodsService.updateGoodsStatus(id, body.get("status"), userId);
    }

    @DeleteMapping("/{id}")
    public Result deleteGoods(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.unauthorized("Not logged in");
        }
        return goodsService.deleteGoods(id, userId);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }
}
