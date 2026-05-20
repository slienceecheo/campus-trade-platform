package com.campus.trade.consumer;

import com.campus.trade.config.RabbitMQConfig;
import com.campus.trade.entity.Notification;
import com.campus.trade.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class TradeCompleteConsumer {

    @Autowired
    private NotificationMapper notificationMapper;

    @RabbitListener(queues = RabbitMQConfig.TRADE_COMPLETE_QUEUE_BUYER)
    public void handleTradeCompleteBuyer(Map<String, Object> message) {
        try {
            Long orderId = ((Number) message.get("orderId")).longValue();
            Long buyerId = ((Number) message.get("buyerId")).longValue();

            Notification notification = new Notification();
            notification.setReceiverId(buyerId);
            notification.setContent("交易已完成，请前往评价");
            notification.setIsRead(0);
            notification.setEventType("TRADE_COMPLETE");
            notification.setRelatedId(orderId);
            notificationMapper.insert(notification);

            log.info("Trade complete notification sent to buyer: buyerId={}, orderId={}", buyerId, orderId);
        } catch (Exception e) {
            log.error("Error processing trade complete buyer message: {}", message, e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.TRADE_COMPLETE_QUEUE_SELLER)
    public void handleTradeCompleteSeller(Map<String, Object> message) {
        try {
            Long orderId = ((Number) message.get("orderId")).longValue();
            Long sellerId = ((Number) message.get("sellerId")).longValue();

            Notification notification = new Notification();
            notification.setReceiverId(sellerId);
            notification.setContent("商品已售出，请确认并评价买家");
            notification.setIsRead(0);
            notification.setEventType("TRADE_COMPLETE");
            notification.setRelatedId(orderId);
            notificationMapper.insert(notification);

            log.info("Trade complete notification sent to seller: sellerId={}, orderId={}", sellerId, orderId);
        } catch (Exception e) {
            log.error("Error processing trade complete seller message: {}", message, e);
        }
    }
}
