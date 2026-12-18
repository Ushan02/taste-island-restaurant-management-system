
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

    private record CustomerLookupRequest(String phone) {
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
