package com.rasahub.order_pos_service.integration.inventory.dto;

public record BranchProductResponse(
        Long id,
        Long branchId,
        String productCode,
        String productName,
        Boolean available
) {
}