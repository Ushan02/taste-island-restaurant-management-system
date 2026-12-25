package com.rasahub.auth_people_service.controller;

import com.rasahub.auth_people_service.dto.customer.CustomerCreateRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerPasswordChangeRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerResponse;
import com.rasahub.auth_people_service.dto.customer.CustomerUpdateRequest;
import com.rasahub.auth_people_service.security.CustomUserPrincipal;
import com.rasahub.auth_people_service.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.rasahub.auth_people_service.dto.customer.PosCustomerLookupRequest;
import com.rasahub.auth_people_service.dto.customer.PosCustomerLookupResponse;
import com.rasahub.auth_people_service.dto.customer.PosCustomerCreateRequest;


@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(
            CustomerService customerService
    ) {
        this.customerService = customerService;
    }

    @PostMapping("/register")
    public ResponseEntity<CustomerResponse> registerCustomer(
            @Valid @RequestBody CustomerCreateRequest request
    ) {

        CustomerResponse response =
                customerService.createCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getMyProfile(
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {

        CustomerResponse response =
                customerService.getMyProfile(
                        principal.getAccountId()
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> updateMyProfile(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CustomerUpdateRequest request
    ) {

        CustomerResponse response =
                customerService.updateMyProfile(
                        principal.getAccountId(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me/password")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CustomerPasswordChangeRequest request
    ) {

        customerService.changePassword(
                principal.getAccountId(),
                request
        );

        return ResponseEntity
                .noContent()
                .build();
    }

    @PostMapping("/pos/lookup")
    @PreAuthorize(
            "hasAnyRole('CASHIER', 'BRANCH_MANAGER', " +
                    "'MAIN_OFFICE_MANAGER', 'OWNER')"
    )
    public ResponseEntity<PosCustomerLookupResponse> lookupCustomerForPos(
            @Valid @RequestBody PosCustomerLookupRequest request
    ) {

        CustomerResponse customer =
                customerService.getCustomerByPhone(
                        request.phone()
                );

        String fullName = (
                customer.getFirstName() + " " +
                        customer.getLastName()
        ).trim();

        PosCustomerLookupResponse response =
                new PosCustomerLookupResponse(
                        customer.getId(),
                        fullName,
                        customer.getPhone()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/pos/register")
    @PreAuthorize(
            "hasAnyRole('CASHIER', 'BRANCH_MANAGER', " +
                    "'MAIN_OFFICE_MANAGER', 'OWNER')"
    )
    public ResponseEntity<PosCustomerLookupResponse> registerCustomerForPos(
            @Valid @RequestBody PosCustomerCreateRequest request
    ) {

        CustomerResponse customer =
                customerService.createPosCustomer(request);

        String fullName = (
                customer.getFirstName() + " " +
                        customer.getLastName()
        ).trim();

        PosCustomerLookupResponse response =
                new PosCustomerLookupResponse(
                        customer.getId(),
                        fullName,
                        customer.getPhone()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}