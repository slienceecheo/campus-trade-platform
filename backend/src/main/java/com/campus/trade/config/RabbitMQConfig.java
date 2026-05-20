package com.campus.trade.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    public static final String GOODS_AUDIT_EXCHANGE = "goods.audit.exchange";
    public static final String GOODS_AUDIT_QUEUE = "goods.audit.queue";

    public static final String ORDER_DELAY_EXCHANGE = "order.delay.exchange";
    public static final String ORDER_DELAY_QUEUE = "order.delay.queue";

    public static final String TRADE_COMPLETE_FANOUT = "trade.complete.fanout";
    public static final String TRADE_COMPLETE_QUEUE_BUYER = "trade.complete.queue.buyer";
    public static final String TRADE_COMPLETE_QUEUE_SELLER = "trade.complete.queue.seller";

    @Bean
    public DirectExchange goodsAuditExchange() {
        return new DirectExchange(GOODS_AUDIT_EXCHANGE);
    }

    @Bean
    public Queue goodsAuditQueue() {
        return QueueBuilder.durable(GOODS_AUDIT_QUEUE).build();
    }

    @Bean
    public Binding goodsAuditBinding() {
        return BindingBuilder.bind(goodsAuditQueue())
                .to(goodsAuditExchange())
                .with("goods.audit");
    }

    @Bean
    public CustomExchange orderDelayExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        return new CustomExchange(ORDER_DELAY_EXCHANGE, "x-delayed-message", true, false, args);
    }

    @Bean
    public Queue orderDelayQueue() {
        return QueueBuilder.durable(ORDER_DELAY_QUEUE).build();
    }

    @Bean
    public Binding orderDelayBinding() {
        return BindingBuilder.bind(orderDelayQueue())
                .to(orderDelayExchange())
                .with("order.delay")
                .noargs();
    }

    @Bean
    public FanoutExchange tradeCompleteFanout() {
        return new FanoutExchange(TRADE_COMPLETE_FANOUT);
    }

    @Bean
    public Queue tradeCompleteQueueBuyer() {
        return QueueBuilder.durable(TRADE_COMPLETE_QUEUE_BUYER).build();
    }

    @Bean
    public Queue tradeCompleteQueueSeller() {
        return QueueBuilder.durable(TRADE_COMPLETE_QUEUE_SELLER).build();
    }

    @Bean
    public Binding tradeCompleteBindingBuyer() {
        return BindingBuilder.bind(tradeCompleteQueueBuyer())
                .to(tradeCompleteFanout());
    }

    @Bean
    public Binding tradeCompleteBindingSeller() {
        return BindingBuilder.bind(tradeCompleteQueueSeller())
                .to(tradeCompleteFanout());
    }
}
