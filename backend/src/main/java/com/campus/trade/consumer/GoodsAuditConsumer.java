package com.campus.trade.consumer;

import com.campus.trade.config.RabbitMQConfig;
import com.campus.trade.constants.GoodsStatus;
import com.campus.trade.entity.Goods;
import com.campus.trade.mapper.GoodsMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class GoodsAuditConsumer {

    @Autowired
    private GoodsMapper goodsMapper;

    @RabbitListener(queues = RabbitMQConfig.GOODS_AUDIT_QUEUE)
    public void handleGoodsAudit(Object message) {
        try {
            Long goodsId;
            if (message instanceof Map) {
                goodsId = ((Number) ((Map<?, ?>) message).get("goodsId")).longValue();
            } else {
                goodsId = ((Number) message).longValue();
            }

            Goods goods = goodsMapper.selectById(goodsId);
            if (goods != null && GoodsStatus.PENDING_AUDIT.equals(goods.getStatus())) {
                goods.setStatus(GoodsStatus.ON_SALE);
                goodsMapper.updateById(goods);
                log.info("Goods audit approved: goodsId={}, title={}", goodsId, goods.getTitle());
            } else {
                log.warn("Goods not found or not in PENDING_AUDIT status: goodsId={}", goodsId);
            }
        } catch (Exception e) {
            log.error("Error processing goods audit message: {}", message, e);
        }
    }
}
