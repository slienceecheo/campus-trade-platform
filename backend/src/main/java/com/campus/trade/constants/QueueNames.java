package com.campus.trade.constants;

public interface QueueNames {

    String GOODS_AUDIT_QUEUE = "goods.audit.queue";
    String GOODS_AUDIT_ROUTING_KEY = "goods.audit";

    String ORDER_DELAY_QUEUE = "order.delay.queue";
    String ORDER_DELAY_ROUTING_KEY = "order.delay";

    String TRADE_COMPLETE_QUEUE_BUYER = "trade.complete.queue.buyer";
    String TRADE_COMPLETE_QUEUE_SELLER = "trade.complete.queue.seller";
}
