
package com.rasahub.auth_people_service.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PosCustomerLookupRequest(

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^\\+947\\d{8}$",
                message = "Phone number must be in +947XXXXXXXX format"
        )
        String phone

) {
}
