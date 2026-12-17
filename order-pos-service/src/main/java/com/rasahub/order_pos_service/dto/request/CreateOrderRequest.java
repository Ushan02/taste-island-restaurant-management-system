package com.rasahub.order_pos_service.dto.request;

import com.rasahub.order_pos_service.enums.OrderChannel;
import com.rasahub.order_pos_service.enums.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public record CreateOrderRequest(

        @NotNull(message = "Branch ID is required")
        @Positive(message = "Branch ID must be positive")
        Long branchId,

        @NotNull(message = "Order channel is required")
        OrderChannel channel,

        @NotNull(message = "Order type is required")
        OrderType orderType,

        @NotBlank(message = "Customer phone is required")
        @Pattern(
                regexp = "^\\+947\\d{8}$",
                message = "Phone must be in +947XXXXXXXX format"
        )
        String customerPhone,

        @Size(max = 120, message = "Customer name must not exceed 120 characters")
        String customerName,

        LocalDateTime scheduledAt,

        @Positive(message = "Delivery area ID must be positive")
        Long deliveryAreaId,

        @Size(max = 500, message = "Delivery address must not exceed 500 characters")
        String deliveryAddress,

        @NotEmpty(message = "At least one order item is required")
        List<@NotNull @Valid OrderItemRequest> items

) {
}
