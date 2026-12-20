
package com.rasahub.order_pos_service.integration.auth;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import com.rasahub.order_pos_service.integration.auth.dto.AuthCustomerResponse;
import org.springframework.http.MediaType;
import java.util.Optional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.time.Duration;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.security.access.AccessDeniedException;

@Service
public class AuthCustomerClient {

    private final RestClient restClient;

    public AuthCustomerClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.auth.base-url}") String authBaseUrl
    ) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = restClientBuilder
                .baseUrl(authBaseUrl)
                .requestFactory(requestFactory)
                .build();
    }




    public Optional<AuthCustomerResponse> findCustomerByPhone(
            String phone,
            String staffJwt
    ) {
        validateLookupRequest(phone, staffJwt);

        try {
            AuthCustomerResponse customer = restClient.post()
                    .uri("/api/v1/customers/pos/lookup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers ->
                            headers.setBearerAuth(staffJwt)
                    )
                    .body(new CustomerLookupRequest(phone))
                    .retrieve()
                    .body(AuthCustomerResponse.class);

            validateCustomerResponse(customer, phone);

            return Optional.of(customer);

        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }

        catch (HttpClientErrorException.Unauthorized ex) {
            throw new IllegalStateException(
                    "Staff authentication failed",
                    ex
            );

        }

        catch (HttpClientErrorException.Forbidden ex) {
            throw new AccessDeniedException(
                    "Staff does not have permission to look up customers",
                    ex
            );
        }

        catch (ResourceAccessException ex) {
            throw new IllegalStateException(
                    "Auth Service is currently unavailable",
                    ex
            );

        } catch (HttpServerErrorException ex) {
            throw new IllegalStateException(
                    "Auth Service encountered an internal error",
                    ex
            );
        }


    }

    public AuthCustomerResponse registerPosCustomer(
            String firstName,
            String lastName,
            String phone,
            String email,
            String staffJwt
    ) {
        validateRegistrationRequest(
                firstName,
                lastName,
                phone,
                email,
                staffJwt
        );

        CustomerRegistrationRequest request =
                new CustomerRegistrationRequest(
                        firstName.trim(),
                        lastName.trim(),
                        phone,
                        email == null || email.isBlank()
                                ? null
                                : email.trim()
                );

        try {

            AuthCustomerResponse customer = restClient.post()
                    .uri("/api/v1/customers/pos/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers ->
                            headers.setBearerAuth(staffJwt)
                    )
                    .body(request)
                    .retrieve()
                    .body(AuthCustomerResponse.class);

            validateCustomerResponse(customer, phone);

            return customer;

        }

        catch (HttpClientErrorException.BadRequest ex) {
            throw new IllegalArgumentException(
                    "Invalid customer registration details", ex
            );
        }
        catch (HttpClientErrorException.Unauthorized ex) {
            throw new AccessDeniedException(
                    "Invalid or expired staff token", ex
            );
        }
        catch (HttpClientErrorException.Forbidden ex) {
            throw new AccessDeniedException(
                    "Staff member cannot register customers", ex
            );
        }
        catch (HttpClientErrorException.Conflict ex) {
            throw new IllegalStateException(
                    "Customer registration conflict", ex
            );
        }
        catch (HttpServerErrorException ex) {
            throw new IllegalStateException(
                    "Auth service failed to register customer", ex
            );
        }
        catch (ResourceAccessException ex) {
            throw new IllegalStateException(
                    "Unable to connect to Auth service", ex
            );
        }
    }

    private record CustomerLookupRequest(String phone) {
    }

    private record CustomerRegistrationRequest(
            String firstName,
            String lastName,
            String phone,
            String email
    ) {
    }

    private void validateLookupRequest(
            String phone,
            String staffJwt
    ) {
        if (phone == null ||
                !phone.matches("^\\+947\\d{8}$")) {

            throw new IllegalArgumentException(
                    "Invalid customer phone number"
            );
        }

        if (staffJwt == null || staffJwt.isBlank()) {

            throw new IllegalArgumentException(
                    "Staff JWT token is required"
            );
        }
    }

    private void validateRegistrationRequest(
            String firstName,
            String lastName,
            String phone,
            String email,
            String staffJwt
    ) {

        validateLookupRequest(phone, staffJwt);

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException(
                    "First name is required"
            );
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException(
                    "Last name is required"
            );
        }

        if (firstName.length() > 60 || lastName.length() > 60) {
            throw new IllegalArgumentException(
                    "Customer names must not exceed 60 characters each"
            );
        }

        if (email != null && email.length() > 100) {
            throw new IllegalArgumentException(
                    "Email must not exceed 100 characters"
            );
        }
    }

    private void validateCustomerResponse(
            AuthCustomerResponse customer,
            String requestedPhone
    ) {
        if (customer == null) {
            throw new IllegalStateException(
                    "Auth Service returned an empty response"
            );
        }

        if (customer.customerId() == null ||
                customer.customerId() <= 0) {
            throw new IllegalStateException(
                    "Invalid customer ID received"
            );
        }

        if (customer.customerName() == null ||
                customer.customerName().isBlank()) {
            throw new IllegalStateException(
                    "Invalid customer name received"
            );
        }

        if (!requestedPhone.equals(customer.phone())) {
            throw new IllegalStateException(
                    "Customer phone number does not match"
            );
        }
    }





}
