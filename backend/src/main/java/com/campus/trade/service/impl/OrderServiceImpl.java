package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.Result;
import com.campus.trade.constants.GoodsStatus;
import com.campus.trade.constants.OrderStatus;
import com.campus.trade.dto.TradeCreateDTO;
import com.campus.trade.entity.Goods;
import com.campus.trade.entity.Notification;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.GoodsMapper;
import com.campus.trade.mapper.NotificationMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.campus.trade.config.RabbitMQConfig.ORDER_DELAY_EXCHANGE;
import static com.campus.trade.config.RabbitMQConfig.TRADE_COMPLETE_FANOUT;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final TradeOrderMapper orderMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;
    private final OrderLockService orderLockService;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public Result createOrder(Long buyerId, TradeCreateDTO dto) {
        Long goodsId = dto.getGoodsId();

        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.badRequest("商品不存在");
        }
        if (!GoodsStatus.ON_SALE.equals(goods.getStatus())) {
            return Result.badRequest("商品已下架或已售出");
        }
        if (buyerId.equals(goods.getSellerId())) {
            return Result.badRequest("不能购买自己的商品");
        }

        boolean locked = orderLockService.tryLock(goodsId, buyerId);
        if (!locked) {
            return Result.error("该商品已被抢走啦~");
        }

        try {
            goods.setStatus(GoodsStatus.LOCKED);
            goodsMapper.updateById(goods);

            TradeOrder order = new TradeOrder();
            order.setBuyerId(buyerId);
            order.setSellerId(goods.getSellerId());
            order.setGoodsId(goodsId);
            order.setStatus(OrderStatus.PENDING);
            orderMapper.insert(order);

            rabbitTemplate.convertAndSend(
                    ORDER_DELAY_EXCHANGE,
                    "order.delay",
                    order.getId(),
                    msg -> {
                        msg.getMessageProperties().setHeader("x-delay", 1800000);
                        return msg;
                    }
            );

            User seller = userMapper.selectById(goods.getSellerId());
            Map<String, Object> data = new HashMap<>();
            data.put("orderId", order.getId());
            if (seller != null) {
                data.put("sellerPhone", seller.getPhone());
                data.put("sellerEmail", seller.getEmail());
            }

            return Result.success(data);
        } catch (Exception e) {
            orderLockService.releaseLock(goodsId);
            throw e;
        }
    }

    @Override
    @Transactional
    public Result confirmOrder(Long orderId, Long userId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return Result.badRequest("订单不存在");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            return Result.badRequest("订单状态异常");
        }
        if (!userId.equals(order.getSellerId())) {
            return Result.forbidden("无权操作此订单");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        order.setCompletedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        Goods goods = goodsMapper.selectById(order.getGoodsId());
        if (goods != null) {
            goods.setStatus(GoodsStatus.SOLD);
            goodsMapper.updateById(goods);
        }

        orderLockService.releaseLock(order.getGoodsId());

        Map<String, Object> msgBody = new HashMap<>();
        msgBody.put("orderId", order.getId());
        msgBody.put("buyerId", order.getBuyerId());
        msgBody.put("sellerId", order.getSellerId());
        msgBody.put("goodsId", order.getGoodsId());
        rabbitTemplate.convertAndSend(TRADE_COMPLETE_FANOUT, "", msgBody);

        Notification notification = new Notification();
        notification.setReceiverId(order.getBuyerId());
        notification.setContent("您的订单已完成，请评价");
        notification.setEventType("ORDER_CONFIRMED");
        notification.setRelatedId(order.getId());
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        return Result.success();
    }

    @Override
    @Transactional
    public Result cancelOrder(Long orderId, Long userId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return Result.badRequest("订单不存在");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            return Result.badRequest("订单状态异常");
        }
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSellerId())) {
            return Result.forbidden("无权操作此订单");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderMapper.updateById(order);

        Goods goods = goodsMapper.selectById(order.getGoodsId());
        if (goods != null) {
            goods.setStatus(GoodsStatus.ON_SALE);
            goodsMapper.updateById(goods);
        }

        orderLockService.releaseLock(order.getGoodsId());

        return Result.success();
    }

    @Override
    public Result getOrderDetail(Long orderId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return Result.badRequest("订单不存在");
        }

        Goods goods = goodsMapper.selectById(order.getGoodsId());
        User buyer = userMapper.selectById(order.getBuyerId());
        User seller = userMapper.selectById(order.getSellerId());

        Map<String, Object> data = new HashMap<>();
        data.put("order", order);
        data.put("goods", goods);
        if (buyer != null) {
            buyer.setPassword(null);
            data.put("buyer", buyer);
        }
        if (seller != null) {
            seller.setPassword(null);
            data.put("seller", seller);
        }

        return Result.success(data);
    }

    @Override
    public Result getMyOrders(Long userId, Integer page, Integer size, String role) {
        Page<TradeOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TradeOrder> wrapper = new LambdaQueryWrapper<>();

        if ("BUYER".equalsIgnoreCase(role)) {
            wrapper.eq(TradeOrder::getBuyerId, userId);
        } else if ("SELLER".equalsIgnoreCase(role)) {
            wrapper.eq(TradeOrder::getSellerId, userId);
        } else {
            return Result.badRequest("无效的角色参数");
        }

        wrapper.orderByDesc(TradeOrder::getCreatedAt);

        Page<TradeOrder> orderPage = orderMapper.selectPage(pageParam, wrapper);

        List<Map<String, Object>> enrichedRecords = new ArrayList<>();
        for (TradeOrder order : orderPage.getRecords()) {
            Goods goods = goodsMapper.selectById(order.getGoodsId());

            User otherUser;
            if ("BUYER".equalsIgnoreCase(role)) {
                otherUser = userMapper.selectById(order.getSellerId());
            } else {
                otherUser = userMapper.selectById(order.getBuyerId());
            }
            if (otherUser != null) {
                otherUser.setPassword(null);
            }

            Map<String, Object> item = new HashMap<>();
            item.put("order", order);
            item.put("goods", goods);
            item.put("otherUser", otherUser);
            enrichedRecords.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", enrichedRecords);
        result.put("total", orderPage.getTotal());
        result.put("page", orderPage.getCurrent());
        result.put("size", orderPage.getSize());
        result.put("pages", orderPage.getPages());

        return Result.success(result);
    }
}
