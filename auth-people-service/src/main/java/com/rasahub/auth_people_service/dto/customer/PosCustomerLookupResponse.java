
package com.rasahub.auth_people_service.dto.customer;

public record PosCustomerLookupResponse(
        Long customerId,
        String customerName,
        String phone
) {
}
