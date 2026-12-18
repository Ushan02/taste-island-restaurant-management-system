package com.rasahub.auth_people_service.service.impl;

import com.rasahub.auth_people_service.dto.customer.CustomerCreateRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerPasswordChangeRequest;
import com.rasahub.auth_people_service.dto.customer.CustomerResponse;
import com.rasahub.auth_people_service.dto.customer.CustomerUpdateRequest;
import com.rasahub.auth_people_service.entity.AuthAccount;
import com.rasahub.auth_people_service.entity.Customer;
import com.rasahub.auth_people_service.enums.Role;
import com.rasahub.auth_people_service.exception.BusinessRuleException;
import com.rasahub.auth_people_service.exception.ResourceNotFoundException;
import com.rasahub.auth_people_service.repository.AuthAccountRepository;
import com.rasahub.auth_people_service.repository.CustomerRepository;
import com.rasahub.auth_people_service.service.CustomerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rasahub.auth_people_service.dto.customer.PosCustomerCreateRequest;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final AuthAccountRepository authAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImpl(
            CustomerRepository customerRepository,
            AuthAccountRepository authAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.authAccountRepository = authAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(
            CustomerCreateRequest request
    ) {

        String firstName =
                request.getFirstName().trim();

        String lastName =
                request.getLastName().trim();

        String phone = normalizePhone(request.getPhone());

        String email =
                request.getEmail() == null ||
                        request.getEmail().isBlank()
                        ? null
                        : request.getEmail()
                        .trim()
                        .toLowerCase(java.util.Locale.ROOT);

        if (email != null && customerRepository.existsByEmail(email)) {
            throw new BusinessRuleException(
                    "A customer with this email already exists"
            );
        }

        if (customerRepository.existsByPhone(phone)) {
            throw new BusinessRuleException(
                    "A customer with this phone number already exists"
            );
        }

        String encodedPassword =
                passwordEncoder.encode(
                        request.getPassword()
                );

        AuthAccount authAccount =
                new AuthAccount(
                        encodedPassword,
                        Role.CUSTOMER
                );

        authAccount =
                authAccountRepository.save(authAccount);

        Customer customer =
                new Customer(
                        firstName,
                        lastName,
                        phone,
                        email
                );

        customer.setMarketingConsent(
                request.isMarketingConsent()
        );

        customer.setAuthAccount(authAccount);

        Customer savedCustomer =
                customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponse createPosCustomer(
            PosCustomerCreateRequest request
    ) {

        String firstName = request.getFirstName().trim();

        String lastName = request.getLastName().trim();

        String phone = normalizePhone(request.getPhone());

        String email =
                request.getEmail() == null ||
                        request.getEmail().isBlank()
                        ? null
                        : request.getEmail()
                        .trim()
                        .toLowerCase(java.util.Locale.ROOT);

        if (customerRepository.existsByPhone(phone)) {
            throw new BusinessRuleException(
                    "A customer with this phone number already exists"
            );
        }

        if (email != null && customerRepository.existsByEmail(email)) {
            throw new BusinessRuleException(
                    "A customer with this email already exists"
            );
        }

        Customer customer =
                new Customer(
                        firstName,
                        lastName,
                        phone,
                        email
                );

        customer.setMarketingConsent(false);

        Customer savedCustomer =
                customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(
            Long accountId
    ) {

        Customer customer =
                findCustomerByAccountId(accountId);

        return toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse updateMyProfile(
            Long accountId,
            CustomerUpdateRequest request
    ) {

        Customer customer =
                findCustomerByAccountId(accountId);

        String firstName =
                request.getFirstName().trim();

        String lastName =
                request.getLastName().trim();

        String phone = normalizePhone(request.getPhone());

        String email =
                request.getEmail() == null
                        ? customer.getEmail()
                        : request.getEmail().isBlank()
                        ? null
                        : request.getEmail()
                        .trim()
                        .toLowerCase(java.util.Locale.ROOT);

        if (email != null && customerRepository.existsByEmailAndIdNot(
                email,
                customer.getId()
        )) {
            throw new BusinessRuleException(
                    "A customer with this email already exists"
            );
        }

        if (customerRepository.existsByPhoneAndIdNot(
                phone,
                customer.getId()
        )) {
            throw new BusinessRuleException(
                    "A customer with this phone number already exists"
            );
        }

        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setPhone(phone);
        customer.setEmail(email);

        customer.setMarketingConsent(
                request.getMarketingConsent()
        );

        Customer savedCustomer =
                customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Override
    @Transactional
    public void changePassword(
            Long accountId,
            CustomerPasswordChangeRequest request
    ) {

        AuthAccount authAccount =
                authAccountRepository.findById(accountId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                )
                        );

        boolean currentPasswordMatches =
                passwordEncoder.matches(
                        request.getCurrentPassword(),
                        authAccount.getPasswordHash()
                );

        if (!currentPasswordMatches) {
            throw new BusinessRuleException(
                    "Current password is incorrect"
            );
        }

        boolean newPasswordSameAsCurrent =
                passwordEncoder.matches(
                        request.getNewPassword(),
                        authAccount.getPasswordHash()
                );

        if (newPasswordSameAsCurrent) {
            throw new BusinessRuleException(
                    "New password must be different from the current password"
            );
        }

        String encodedNewPassword =
                passwordEncoder.encode(
                        request.getNewPassword()
                );

        authAccount.setPasswordHash(
                encodedNewPassword
        );

        authAccountRepository.save(authAccount);
    }

    private Customer findCustomerByAccountId(
            Long accountId
    ) {

        return customerRepository
                .findByAuthAccount_Id(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer profile not found"
                        )
                );
    }

    private CustomerResponse toResponse(
            Customer customer
    ) {

        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.isMarketingConsent(),
                customer.getAuthAccount() != null
        );
    }


    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByPhone(String phone) {

        if (phone == null ||
                !phone.matches("^\\+947\\d{8}$")) {

            throw new IllegalArgumentException(
                    "Phone number must be in +947XXXXXXXX format"
            );
        }

        Customer customer = customerRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"
                        )
                );

        return toResponse(customer);
    }



    private String normalizePhone(String phone) {

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number is required"
            );
        }

        String normalizedPhone = phone.trim();

        if (!normalizedPhone.matches("^\\+947\\d{8}$")) {
            throw new IllegalArgumentException(
                    "Phone number must be in +947XXXXXXXX format"
            );
        }

        return normalizedPhone;
    }


}