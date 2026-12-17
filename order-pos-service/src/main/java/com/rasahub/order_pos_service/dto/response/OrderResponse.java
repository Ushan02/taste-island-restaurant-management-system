
package com.rasahub.order_pos_service.dto.response;

import com.rasahub.order_pos_service.entity.Order;
import com.rasahub.order_pos_service.entity.OrderItem;

import com.rasahub.order_pos_service.enums.CustomerType;
import com.rasahub.order_pos_service.enums.OrderChannel;
import com.rasahub.order_pos_service.enums.OrderStatus;
import com.rasahub.order_pos_service.enums.OrderType;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Getter
public final class OrderResponse {

    private final Long id;
    private final Long branchId;
    private final Long customerId;
    private final Integer orderNumber;
    private final LocalDate orderDate;
    private final OrderChannel channel;
    private final OrderType orderType;
    private final CustomerType customerType;
    private final OrderStatus status;
    private final String customerName;
    private final String customerPhone;
    private final LocalDateTime scheduledAt;
    private final BigDecimal subtotal;
    private final BigDecimal discountTotal;
    private final BigDecimal deliveryFee;
    private final BigDecimal grandTotal;
    private final List<OrderItemResponse> items;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime completedAt;

    public OrderResponse(
            Order order,
            List<OrderItem> orderItems
    ) {

        Objects.requireNonNull(order, "Order is required");
        Objects.requireNonNull(orderItems, "Order items are required");

        this.id = order.getId();
        this.branchId = order.getBranchId();
        this.customerId = order.getCustomerId();
        this.orderNumber = order.getOrderNumber();
        this.orderDate = order.getOrderDate();
        this.channel = order.getChannel();
        this.orderType = order.getOrderType();
        this.customerType = order.getCustomerType();
        this.status = order.getStatus();
        this.customerName = order.getCustomerName();
        this.customerPhone = order.getCustomerPhone();
        this.scheduledAt = order.getScheduledAt();
        this.subtotal = order.getSubtotal();
        this.discountTotal = order.getDiscountTotal();
        this.deliveryFee = order.getDeliveryFee();
        this.grandTotal = order.getGrandTotal();

        this.items = orderItems.stream()
                .map(OrderItemResponse::new)
                .toList();

        this.createdAt = order.getCreatedAt();
        this.updatedAt = order.getUpdatedAt();
        this.completedAt = order.getCompletedAt();
    }
}
