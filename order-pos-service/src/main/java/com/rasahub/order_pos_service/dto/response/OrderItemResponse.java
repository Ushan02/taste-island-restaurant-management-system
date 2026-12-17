package com.rasahub.order_pos_service.dto.response;

import com.rasahub.order_pos_service.entity.OrderItem;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
public final class OrderItemResponse {

    private final Long id;
    private final Long productId;
    private final Long variantId;
    private final Long categoryId;
    private final String productName;
    private final String variantName;
    private final Integer quantity;
    private final BigDecimal originalUnitPrice;
    private final BigDecimal discountAmount;
    private final BigDecimal finalUnitPrice;
    private final BigDecimal lineTotal;

    public OrderItemResponse(OrderItem item) {

        this.id = item.getId();
        this.productId = item.getProductId();
        this.variantId = item.getVariantId();
        this.categoryId = item.getCategoryId();
        this.productName = item.getProductName();
        this.variantName = item.getVariantName();
        this.quantity = item.getQuantity();
        this.originalUnitPrice = item.getOriginalUnitPrice();
        this.discountAmount = item.getDiscountAmount();
        this.finalUnitPrice = item.getFinalUnitPrice();
        this.lineTotal = item.getLineTotal();
    }
}
