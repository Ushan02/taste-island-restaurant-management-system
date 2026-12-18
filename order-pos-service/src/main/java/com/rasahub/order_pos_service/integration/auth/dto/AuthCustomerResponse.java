
package com.rasahub.order_pos_service.integration.auth.dto;

public record AuthCustomerResponse(
        Long customerId,
        String customerName,
        String phone
) {
}
