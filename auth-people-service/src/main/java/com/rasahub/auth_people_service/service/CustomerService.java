package com.rasahub.auth_people_service.service;

import com.rasahub.auth_people_service.dto.customer.CustomerCreateRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerPasswordChangeRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerResponse;
import com.rasahub.auth_people_service.dto.customer.CustomerUpdateRequest;
import com.rasahub.auth_people_service.dto.customer.PosCustomerCreateRequest;

public interface CustomerService {

    CustomerResponse createCustomer(
            CustomerCreateRequest request
    );

    CustomerResponse getMyProfile(
            Long accountId
    );

    CustomerResponse updateMyProfile(
            Long accountId,
            CustomerUpdateRequest request
    );

    CustomerResponse createPosCustomer(
            PosCustomerCreateRequest request
    );

    void changePassword(
            Long accountId,
            CustomerPasswordChangeRequest request
    );

    CustomerResponse getCustomerByPhone(String phone);
}