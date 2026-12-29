package com.rasahub.order_pos_service.service.impl;

import com.rasahub.order_pos_service.dto.request.CreateOrderRequest;
import com.rasahub.order_pos_service.dto.request.OrderItemRequest;
import com.rasahub.order_pos_service.dto.response.OrderResponse;
import com.rasahub.order_pos_service.entity.Order;
import com.rasahub.order_pos_service.entity.OrderItem;
import com.rasahub.order_pos_service.entity.OrderStatusHistory;
import com.rasahub.order_pos_service.enums.CustomerType;
import com.rasahub.order_pos_service.enums.OrderChannel;
import com.rasahub.order_pos_service.enums.OrderStatus;
import com.rasahub.order_pos_service.enums.OrderType;
import com.rasahub.order_pos_service.integration.auth.AuthCustomerClient;
import com.rasahub.order_pos_service.integration.auth.dto.AuthCustomerResponse;
import com.rasahub.order_pos_service.integration.inventory.ProductInventoryClient;
import com.rasahub.order_pos_service.integration.inventory.dto.ProductVariantResponse;
import com.rasahub.order_pos_service.repository.OrderItemRepository;
import com.rasahub.order_pos_service.repository.OrderRepository;
import com.rasahub.order_pos_service.repository.OrderStatusHistoryRepository;
import com.rasahub.order_pos_service.service.DailyOrderNumberService;
import com.rasahub.order_pos_service.service.OrderPricingService;
import com.rasahub.order_pos_service.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import com.rasahub.order_pos_service.security.CurrentUserService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Colombo");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final AuthCustomerClient authCustomerClient;
    private final ProductInventoryClient productInventoryClient;
    private final OrderPricingService orderPricingService;
    private final DailyOrderNumberService dailyOrderNumberService;
    private final TransactionTemplate transactionTemplate;
    private final CurrentUserService currentUserService;


    private record ValidatedOrderItem(
            Long productId,
            ProductVariantResponse variant,
            Integer quantity
    ) {
    }


    private record PricedOrderItem(
            Long productId,
            ProductVariantResponse variant,
            Integer quantity,
            BigDecimal originalUnitPrice,
            BigDecimal discountAmount,
            BigDecimal finalUnitPrice,
            BigDecimal lineTotal
    ) {
    }


    private record OrderPricingResult(
            List<PricedOrderItem> items,
            BigDecimal subtotal,
            BigDecimal discountTotal,
            BigDecimal deliveryFee,
            BigDecimal grandTotal
    ) {
    }


    @Override
    public OrderResponse createOrder(
            CreateOrderRequest request,
            String staffJwt
    ) {

        validateCreateOrderRequest(request);

        // Validate POS staff role and branch access
        currentUserService.validatePosBranchAccess(
                request.branchId()
        );

        Optional<AuthCustomerResponse> customer =
                resolveCustomer(request, staffJwt);

        List<ValidatedOrderItem> validatedItems =
                resolveOrderItems(request, staffJwt);

        // Delivery fee integration will be implemented later.
        if (request.orderType() == OrderType.DELIVERY) {

            throw new UnsupportedOperationException(
                    "Delivery fee calculation is not implemented yet"
            );
        }

        BigDecimal deliveryFee = BigDecimal.ZERO;

        OrderPricingResult pricingResult =
                calculateOrderPricing(
                        validatedItems,
                        deliveryFee
                );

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

        return transactionTemplate.execute(transactionStatus -> {

            LocalDate businessDate = getBusinessDate();

            int orderNumber =
                    dailyOrderNumberService.generateNextOrderNumber(
                            request.branchId(),
                            businessDate
                    );

            Order savedOrder =
                    saveOrder(
                            request,
                            resolvedCustomer,
                            customerType,
                            pricingResult,
                            businessDate,
                            orderNumber
                    );

            List<OrderItem> savedOrderItems =
                    saveOrderItems(
                            savedOrder,
                            pricingResult.items()
                    );

            saveInitialOrderStatus(savedOrder);

            return new OrderResponse(
                    savedOrder,
                    savedOrderItems
            );
        });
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

            if (item.variantId() == null
                    || item.variantId() <= 0) {
                throw new IllegalArgumentException(
                        "Valid variant ID is required"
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


    private List<ValidatedOrderItem> resolveOrderItems(
            CreateOrderRequest request,
            String staffJwt
    ) {

        List<ValidatedOrderItem> validatedItems =
                new ArrayList<>();

        for (OrderItemRequest item : request.items()) {

            ProductVariantResponse variant =
                    productInventoryClient.getValidatedProductVariant(
                            request.branchId(),
                            item.productId(),
                            item.variantId(),
                            staffJwt
                    );

            ValidatedOrderItem validatedItem =
                    new ValidatedOrderItem(
                            item.productId(),
                            variant,
                            item.quantity()
                    );

            validatedItems.add(validatedItem);
        }

        return List.copyOf(validatedItems);
    }


    private OrderPricingResult calculateOrderPricing(
            List<ValidatedOrderItem> validatedItems,
            BigDecimal deliveryFee
    ) {

        List<PricedOrderItem> pricedItems =
                new ArrayList<>();

        List<BigDecimal> originalLineTotals =
                new ArrayList<>();

        BigDecimal discountTotal = BigDecimal.ZERO;

        for (ValidatedOrderItem item : validatedItems) {

            BigDecimal originalUnitPrice =
                    item.variant().price();

            // Discount integration will be implemented later.
            BigDecimal discountPerUnit = BigDecimal.ZERO;

            BigDecimal lineTotal =
                    orderPricingService.calculateLineTotal(
                            originalUnitPrice,
                            discountPerUnit,
                            item.quantity()
                    );

            BigDecimal finalUnitPrice =
                    originalUnitPrice.subtract(discountPerUnit);

            BigDecimal originalLineTotal =
                    originalUnitPrice.multiply(
                            BigDecimal.valueOf(item.quantity())
                    );

            BigDecimal lineDiscount =
                    discountPerUnit.multiply(
                            BigDecimal.valueOf(item.quantity())
                    );

            discountTotal = discountTotal.add(lineDiscount);

            originalLineTotals.add(originalLineTotal);

            PricedOrderItem pricedItem =
                    new PricedOrderItem(
                            item.productId(),
                            item.variant(),
                            item.quantity(),
                            originalUnitPrice,
                            discountPerUnit,
                            finalUnitPrice,
                            lineTotal
                    );

            pricedItems.add(pricedItem);
        }

        BigDecimal subtotal =
                orderPricingService.calculateSubtotal(
                        originalLineTotals
                );

        BigDecimal grandTotal =
                orderPricingService.calculateGrandTotal(
                        subtotal,
                        discountTotal,
                        deliveryFee
                );

        return new OrderPricingResult(
                List.copyOf(pricedItems),
                subtotal,
                discountTotal,
                deliveryFee,
                grandTotal
        );
    }


    private Order saveOrder(
            CreateOrderRequest request,
            AuthCustomerResponse customer,
            CustomerType customerType,
            OrderPricingResult pricingResult,
            LocalDate businessDate,
            int orderNumber
    ) {

        Order order = new Order();

        // Branch information
        order.setBranchId(request.branchId());

        // Customer information
        order.setCustomerId(customer.customerId());
        order.setCustomerType(customerType);
        order.setCustomerName(customer.customerName());
        order.setCustomerPhone(customer.phone());

        // Order identification
        order.setOrderNumber(orderNumber);
        order.setOrderDate(businessDate);

        // Order information
        order.setChannel(request.channel());
        order.setOrderType(request.orderType());
        order.setStatus(OrderStatus.PENDING);
        order.setScheduledAt(request.scheduledAt());

        // Pricing information
        order.setSubtotal(pricingResult.subtotal());
        order.setDiscountTotal(pricingResult.discountTotal());
        order.setDeliveryFee(pricingResult.deliveryFee());
        order.setGrandTotal(pricingResult.grandTotal());

        // Authenticated staff information
        order.setCreatedBy(
                currentUserService.getCurrentAccountId()
        );

        return orderRepository.save(order);
    }


    private List<OrderItem> saveOrderItems(
            Order savedOrder,
            List<PricedOrderItem> pricedItems
    ) {

        List<OrderItem> orderItems = new ArrayList<>();

        for (PricedOrderItem pricedItem : pricedItems) {

            OrderItem orderItem = new OrderItem();

            // Order relationship
            orderItem.setOrder(savedOrder);

            // Product information
            orderItem.setProductId(
                    pricedItem.productId()
            );

            orderItem.setVariantId(
                    pricedItem.variant().id()
            );

            orderItem.setProductName(
                    pricedItem.variant().productName()
            );

            orderItem.setVariantName(
                    pricedItem.variant().name()
            );

            // Quantity
            orderItem.setQuantity(
                    pricedItem.quantity()
            );

            // Pricing information
            orderItem.setOriginalUnitPrice(
                    pricedItem.originalUnitPrice()
            );

            orderItem.setDiscountAmount(
                    pricedItem.discountAmount()
            );

            orderItem.setFinalUnitPrice(
                    pricedItem.finalUnitPrice()
            );

            orderItem.setLineTotal(
                    pricedItem.lineTotal()
            );

            orderItems.add(orderItem);
        }

        return orderItemRepository.saveAll(orderItems);
    }


    private void saveInitialOrderStatus(
            Order savedOrder
    ) {

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(savedOrder);

        history.setPreviousStatus(null);

        history.setNewStatus(savedOrder.getStatus());

        history.setChangedBy(savedOrder.getCreatedBy());

        orderStatusHistoryRepository.save(history);
    }


    private LocalDate getBusinessDate() {

        return LocalDate.now(BUSINESS_ZONE);
    }


    private String[] splitCustomerName(
            String customerName
    ) {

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

        // Validate order ID
        if (orderId == null || orderId <= 0) {

            throw new IllegalArgumentException(
                    "Valid order ID is required"
            );
        }

        // Get authenticated staff branch ID
        Long branchId =
                currentUserService.getCurrentBranchId();

        // Validate staff role and branch assignment
        currentUserService.validatePosBranchAccess(
                branchId
        );

        // Retrieve order belonging to the authenticated branch
        Order order =
                orderRepository.findByIdAndBranchId(
                        orderId,
                        branchId
                ).orElseThrow(
                        () -> new EntityNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );

        // Retrieve order items
        List<OrderItem> items =
                orderItemRepository.findByOrderIdOrderByIdAsc(
                        order.getId()
                );

        // Return order response
        return new OrderResponse(
                order,
                items
        );
    }
}