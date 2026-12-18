package com.rasahub.order_pos_service.service;

import com.rasahub.order_pos_service.dto.request.CreateOrderRequest;
import com.rasahub.order_pos_service.dto.response.OrderResponse;

public interface OrderService {

    OrderResponse createOrder(
            CreateOrderRequest request,
            String staffJwt
    );

    OrderResponse getOrderById(Long orderId);
}
