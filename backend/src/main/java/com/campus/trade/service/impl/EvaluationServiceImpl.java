package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.trade.common.Result;
import com.campus.trade.constants.OrderStatus;
import com.campus.trade.dto.EvaluationDTO;
import com.campus.trade.entity.Evaluation;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.EvaluationMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationMapper evaluationMapper;
    private final TradeOrderMapper tradeOrderMapper;
    private final UserMapper userMapper;

    @Override
    public Result submitEvaluation(Long reviewerId, EvaluationDTO dto) {
        TradeOrder order = tradeOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!OrderStatus.CONFIRMED.equals(order.getStatus())) {
            return Result.error("订单状态不是已完成，无法评价");
        }
        boolean isBuyer = order.getBuyerId().equals(reviewerId);
        boolean isSeller = order.getSellerId().equals(reviewerId);
        if (!isBuyer && !isSeller) {
            return Result.error("您无权评价此订单");
        }
        QueryWrapper<Evaluation> checkWrapper = new QueryWrapper<>();
        checkWrapper.eq("order_id", dto.getOrderId())
                .eq("reviewer_id", reviewerId);
        if (evaluationMapper.selectCount(checkWrapper) > 0) {
            return Result.error("您已评价过此订单");
        }
        Long revieweeId = dto.getRevieweeId();
        if (revieweeId == null) {
            revieweeId = isBuyer ? order.getSellerId() : order.getBuyerId();
        }
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(dto.getOrderId());
        evaluation.setReviewerId(reviewerId);
        evaluation.setRevieweeId(revieweeId);
        evaluation.setRating(dto.getRating());
        evaluation.setContent(dto.getContent());
        evaluationMapper.insert(evaluation);

        User reviewee = userMapper.selectById(revieweeId);
        if (reviewee != null) {
            int scoreChange;
            switch (dto.getRating().toUpperCase()) {
                case "GOOD":
                    scoreChange = 5;
                    break;
                case "NEUTRAL":
                    scoreChange = 0;
                    break;
                case "BAD":
                    scoreChange = -5;
                    break;
                default:
                    scoreChange = 0;
            }
            reviewee.setCreditScore(reviewee.getCreditScore() == null ? 100 + scoreChange : reviewee.getCreditScore() + scoreChange);
            userMapper.updateById(reviewee);
        }

        return Result.success();
    }

    @Override
    public Result getMyEvaluations(Long userId) {
        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("reviewee_id", userId)
                .orderByDesc("created_at");
        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);

        List<Map<String, Object>> result = evaluations.stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", e.getId());
            map.put("orderId", e.getOrderId());
            map.put("reviewerId", e.getReviewerId());
            map.put("revieweeId", e.getRevieweeId());
            map.put("rating", e.getRating());
            map.put("content", e.getContent());
            map.put("createdAt", e.getCreatedAt());
            User reviewer = userMapper.selectById(e.getReviewerId());
            map.put("reviewerUsername", reviewer != null ? reviewer.getUsername() : null);
            return map;
        }).collect(Collectors.toList());

        return Result.success(result);
    }

    @Override
    public Result getOrderEvaluation(Long orderId) {
        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId);
        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);

        List<Map<String, Object>> result = evaluations.stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", e.getId());
            map.put("orderId", e.getOrderId());
            map.put("reviewerId", e.getReviewerId());
            map.put("revieweeId", e.getRevieweeId());
            map.put("rating", e.getRating());
            map.put("content", e.getContent());
            map.put("createdAt", e.getCreatedAt());
            User reviewer = userMapper.selectById(e.getReviewerId());
            map.put("reviewerUsername", reviewer != null ? reviewer.getUsername() : null);
            return map;
        }).collect(Collectors.toList());

        return Result.success(result);
    }
}
