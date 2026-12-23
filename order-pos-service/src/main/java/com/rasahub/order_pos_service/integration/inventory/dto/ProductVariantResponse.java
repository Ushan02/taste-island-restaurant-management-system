package com.rasahub.order_pos_service.integration.inventory.dto;

import java.math.BigDecimal;

public record ProductVariantResponse(
        Long id,
        String variantCode,
        String productCode,
        String productName,
        String name,
        BigDecimal price,
        Boolean active
) {
}