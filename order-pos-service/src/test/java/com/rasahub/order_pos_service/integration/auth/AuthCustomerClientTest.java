package com.rasahub.order_pos_service.integration.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class AuthCustomerClientTest {

    @Autowired
    private AuthCustomerClient authCustomerClient;

    @Test
    void shouldFindExistingCustomerByPhone() {

        String phone = System.getenv("TEST_CUSTOMER_PHONE");
        String staffJwt = System.getenv("TEST_STAFF_JWT");

        assertNotNull(phone);
        assertNotNull(staffJwt);

        var customer = authCustomerClient
                .findCustomerByPhone(phone, staffJwt);

        assertTrue(customer.isPresent());
        assertNotNull(customer.get().customerId());
        assertNotNull(customer.get().customerName());
        assertEquals(phone, customer.get().phone());
    }


}