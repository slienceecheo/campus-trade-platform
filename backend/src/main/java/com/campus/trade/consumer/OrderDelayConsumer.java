package com.campus.trade.consumer;

import com.campus.trade.config.RabbitMQConfig;
import com.campus.trade.constants.GoodsStatus;
import com.campus.trade.constants.OrderStatus;
import com.campus.trade.entity.Goods;
import com.campus.trade.entity.Notification;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.mapper.GoodsMapper;
import com.campus.trade.mapper.NotificationMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderDelayConsumer {

    @Autowired
    private TradeOrderMapper tradeOrderMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @RabbitListener(queues = RabbitMQConfig.ORDER_DELAY_QUEUE)
    public void handleOrderDelay(Long orderId) {
        try {
            TradeOrder order = tradeOrderMapper.selectById(orderId);
            if (order == null) {
                log.warn("Order not found: orderId={}", orderId);
                return;
            }

            if (!OrderStatus.PENDING.equals(order.getStatus())) {
                log.info("Order already processed: orderId={}, status={}", orderId, order.getStatus());
                return;
            }

            order.setStatus(OrderStatus.CANCELLED);
            tradeOrderMapper.updateById(order);

            Goods goods = goodsMapper.selectById(order.getGoodsId());
            if (goods != null && GoodsStatus.LOCKED.equals(goods.getStatus())) {
                goods.setStatus(GoodsStatus.ON_SALE);
                goodsMapper.updateById(goods);
            }

            String lockKey = "order:lock:" + order.getGoodsId();
            redisTemplate.delete(lockKey);

            Notification buyerNotif = new Notification();
            buyerNotif.setReceiverId(order.getBuyerId());
            buyerNotif.setContent("您的订单已超时自动取消");
            buyerNotif.setIsRead(0);
            buyerNotif.setEventType("ORDER_CANCELLED");
            buyerNotif.setRelatedId(orderId);
            notificationMapper.insert(buyerNotif);

            Notification sellerNotif = new Notification();
            sellerNotif.setReceiverId(order.getSellerId());
            sellerNotif.setContent("订单已超时自动取消");
            sellerNotif.setIsRead(0);
            sellerNotif.setEventType("ORDER_CANCELLED");
            sellerNotif.setRelatedId(orderId);
            notificationMapper.insert(sellerNotif);

            log.info("Order auto-cancelled: orderId={}, goodsId={}", orderId, order.getGoodsId());
        } catch (Exception e) {
            log.error("Error processing order delay message: orderId={}", orderId, e);
        }
    }
}
