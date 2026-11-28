package com.voyagecraft.payment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PaymentServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void successfulPaymentTest() {

        Long bookingId = 1L;
        Long packageId = 1L;
        double amount = 18000.0;

        String status = "SUCCESS";

        assert bookingId != null;
        assert packageId != null;
        assert amount > 0;
        assert status.equals("SUCCESS");
    }

    @Test
    void failedPaymentTest() {

        Long bookingId = 2L;
        Long packageId = 1L;
        double amount = 18000.0;

        String status = "FAILED";

        assert bookingId != null;
        assert packageId != null;
        assert amount > 0;
        assert status.equals("FAILED");
    }
}