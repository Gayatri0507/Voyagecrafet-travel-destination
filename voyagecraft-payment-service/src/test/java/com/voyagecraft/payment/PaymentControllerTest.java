package com.voyagecraft.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentRepository repo;

    @Mock
    private RestClient.Builder clients;

    private RestClient.Builder realBuilder;

    private RestClient restClient;

    private MockRestServiceServer mockServer;

    private PaymentController controller;


    // =========================================================
    // SETUP
    // =========================================================

    @BeforeEach
    void setup() {

        // Create real RestClient builder
        realBuilder = RestClient.builder();

        // Connect MockRestServiceServer
        mockServer =
                MockRestServiceServer
                        .bindTo(realBuilder)
                        .build();

        // Create real RestClient
        restClient = realBuilder.build();

        // Mock Builder returns real RestClient
        when(clients.build())
                .thenReturn(restClient);

        // Create controller
        controller =
                new PaymentController(
                        repo,
                        clients
                );
    }


    // =========================================================
    // TEST 1 - SUCCESSFUL PAYMENT
    // =========================================================

    @Test
    void successfulPayment_shouldReturnSuccess() {

        // -----------------------------------------------------
        // Payment object that repository will return
        // -----------------------------------------------------

        Payment savedPayment =
                new Payment(
                        10L,
                        5000,
                        "SUCCESS"
                );

        savedPayment.setPaymentId(101L);

        when(repo.save(any(Payment.class)))
                .thenReturn(savedPayment);


        // -----------------------------------------------------
        // PACKAGE SERVICE - RESERVE PACKAGE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/1/reserve"
                )
        )
        .andExpect(method(HttpMethod.PUT))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess()
        );


        // -----------------------------------------------------
        // REQUEST
        // -----------------------------------------------------

        PaymentController.PaymentRequest request =
                new PaymentController.PaymentRequest(
                        10L,
                        1L,
                        5000
                );


        // -----------------------------------------------------
        // CALL CONTROLLER
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.pay(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(200);

        assertThat(response.getBody())
                .isEqualTo(savedPayment);

        assertThat(savedPayment.getBookingId())
                .isEqualTo(10L);

        assertThat(savedPayment.getAmount())
                .isEqualTo(5000);

        assertThat(savedPayment.getStatus())
                .isEqualTo("SUCCESS");

        verify(repo, atLeastOnce())
                .save(any(Payment.class));

        mockServer.verify();
    }


    // =========================================================
    // TEST 2 - PACKAGE UNAVAILABLE / PAYMENT FAILURE
    // =========================================================

    @Test
    void packageUnavailable_shouldReturnPaymentFailed() {

        // -----------------------------------------------------
        // Failed Payment
        // -----------------------------------------------------

        Payment failedPayment =
                new Payment(
                        10L,
                        5000,
                        "FAILED"
                );

        failedPayment.setPaymentId(102L);

        when(repo.save(any(Payment.class)))
                .thenReturn(failedPayment);


        // -----------------------------------------------------
        // PACKAGE SERVICE FAILURE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/1/reserve"
                )
        )
        .andExpect(method(HttpMethod.PUT))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                org.springframework.test.web.client.response.MockRestResponseCreators
                        .withBadRequest()
        );


        // -----------------------------------------------------
        // REQUEST
        // -----------------------------------------------------

        PaymentController.PaymentRequest request =
                new PaymentController.PaymentRequest(
                        10L,
                        1L,
                        5000
                );


        // -----------------------------------------------------
        // CALL CONTROLLER
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.pay(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY HTTP STATUS
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(400);


        // -----------------------------------------------------
        // VERIFY PAYMENT STATUS
        // -----------------------------------------------------

        assertThat(failedPayment.getStatus())
                .isEqualTo("FAILED");


        // -----------------------------------------------------
        // VERIFY PAYMENT SAVED
        // -----------------------------------------------------

        verify(repo, atLeastOnce())
                .save(any(Payment.class));


        // -----------------------------------------------------
        // VERIFY ERROR MESSAGE
        // -----------------------------------------------------

        assertThat(response.getBody())
                .isInstanceOf(java.util.Map.class);

        java.util.Map<?, ?> body =
                (java.util.Map<?, ?>) response.getBody();

        assertThat(body.get("message"))
                .isEqualTo(
                        "Payment failed or package unavailable"
                );


        mockServer.verify();
    }
}