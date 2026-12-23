package com.rasahub.order_pos_service.integration.inventory.dto;

public record ProductResponse(
        Long id,
        String productCode,
        String name,
        Boolean active
) {
}