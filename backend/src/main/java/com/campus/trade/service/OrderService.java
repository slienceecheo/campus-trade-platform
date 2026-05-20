package com.campus.trade.service;

import com.campus.trade.common.Result;
import com.campus.trade.dto.TradeCreateDTO;

public interface OrderService {

    Result createOrder(Long buyerId, TradeCreateDTO dto);

    Result confirmOrder(Long orderId, Long userId);

    Result cancelOrder(Long orderId, Long userId);

    Result getOrderDetail(Long orderId);

    Result getMyOrders(Long userId, Integer page, Integer size, String role);
}
