
package com.rasahub.order_pos_service.service.impl;

import com.rasahub.order_pos_service.dto.request.CreateOrderRequest;
import com.rasahub.order_pos_service.dto.request.OrderItemRequest;
import com.rasahub.order_pos_service.dto.response.OrderResponse;
import com.rasahub.order_pos_service.entity.Order;
import com.rasahub.order_pos_service.entity.OrderItem;
import com.rasahub.order_pos_service.enums.OrderChannel;
import com.rasahub.order_pos_service.enums.OrderType;
import com.rasahub.order_pos_service.repository.OrderItemRepository;
import com.rasahub.order_pos_service.repository.OrderRepository;
import com.rasahub.order_pos_service.service.OrderService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {

        validateCreateOrderRequest(request);

        // Customer and product integration will be added next.
        throw new UnsupportedOperationException(
                "Order creation is not implemented yet"
        );
    }

    private void validateCreateOrderRequest(
            CreateOrderRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Order request is required"
            );
        }

        if (request.branchId() == null
                || request.branchId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid branch ID is required"
            );
        }

        if (request.channel() == null) {
            throw new IllegalArgumentException(
                    "Order channel is required"
            );
        }

        if (request.orderType() == null) {
            throw new IllegalArgumentException(
                    "Order type is required"
            );
        }

        if (request.channel() == OrderChannel.ONLINE
                && request.orderType() == OrderType.DINE_IN) {
            throw new IllegalArgumentException(
                    "Online dine-in orders are not allowed"
            );
        }

        if (request.customerPhone() == null
                || !request.customerPhone()
                .matches("^\\+947\\d{8}$")) {
            throw new IllegalArgumentException(
                    "Valid customer phone is required"
            );
        }

        if (request.customerName() != null
                && request.customerName().length() > 120) {
            throw new IllegalArgumentException(
                    "Customer name is too long"
            );
        }

        if (request.items() == null
                || request.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one order item is required"
            );
        }

        for (OrderItemRequest item : request.items()) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Order item cannot be null"
                );
            }

            if (item.productId() == null
                    || item.productId() <= 0) {
                throw new IllegalArgumentException(
                        "Valid product ID is required"
                );
            }

            if (item.variantId() != null
                    && item.variantId() <= 0) {
                throw new IllegalArgumentException(
                        "Variant ID must be positive"
                );
            }

            if (item.quantity() == null
                    || item.quantity() <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be positive"
                );
            }
        }

        if (request.orderType() == OrderType.DELIVERY) {

            if (request.deliveryAreaId() == null
                    || request.deliveryAreaId() <= 0) {
                throw new IllegalArgumentException(
                        "Delivery area is required"
                );
            }

            if (request.deliveryAddress() == null
                    || request.deliveryAddress().isBlank()) {
                throw new IllegalArgumentException(
                        "Delivery address is required"
                );
            }

            if (request.deliveryAddress().length() > 500) {
                throw new IllegalArgumentException(
                        "Delivery address is too long"
                );
            }

        } else {

            if (request.deliveryAreaId() != null
                    || (request.deliveryAddress() != null
                    && !request.deliveryAddress().isBlank())) {
                throw new IllegalArgumentException(
                        "Delivery details are only allowed for delivery orders"
                );
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException(
                    "Valid order ID is required"
            );
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Order not found with ID: " + orderId
                ));

        List<OrderItem> items =
                orderItemRepository.findByOrderIdOrderByIdAsc(
                        orderId
                );

        return new OrderResponse(order, items);
    }
}
