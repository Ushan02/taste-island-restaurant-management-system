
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
import com.rasahub.order_pos_service.integration.auth.AuthCustomerClient;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import com.rasahub.order_pos_service.integration.auth.dto.AuthCustomerResponse;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rasahub.order_pos_service.integration.auth.dto.AuthCustomerResponse;
import java.util.Optional;
import java.util.List;
import com.rasahub.order_pos_service.enums.CustomerType;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final AuthCustomerClient authCustomerClient;

    @Override
    public OrderResponse createOrder(
            CreateOrderRequest request,
            String staffJwt
    ) {

        validateCreateOrderRequest(request);
        Optional<AuthCustomerResponse> customer =
                resolveCustomer(request, staffJwt);

        AuthCustomerResponse resolvedCustomer;
        CustomerType customerType;

        if (customer.isPresent()) {

            resolvedCustomer = customer.get();
            customerType = CustomerType.REGISTERED;

        } else {

            String[] names = splitCustomerName(
                    request.customerName()
            );

            resolvedCustomer = authCustomerClient.registerPosCustomer(
                    names[0],
                    names[1],
                    request.customerPhone(),
                    null,
                    staffJwt
            );

            customerType = CustomerType.NEW;
        }

        Long customerId = resolvedCustomer.customerId();
        String customerName = resolvedCustomer.customerName();
        String customerPhone = resolvedCustomer.phone();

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

    private Optional<AuthCustomerResponse> resolveCustomer(
            CreateOrderRequest request,
            String staffJwt
    ) {
        if (request.channel() != OrderChannel.POS) {
            throw new IllegalArgumentException(
                    "This customer lookup is only available for POS orders"
            );
        }

        return authCustomerClient.findCustomerByPhone(
                request.customerPhone(),
                staffJwt
        );
    }

    private String[] splitCustomerName(String customerName) {

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required"
            );
        }

        String[] names = customerName.trim().split("\\s+", 2);

        if (names.length < 2) {
            throw new IllegalArgumentException(
                    "First name and last name are required"
            );
        }

        return names;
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
