package com.voyagecraft.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingRepository repo;

    @Mock
    private RestClient.Builder clients;

    private RestClient.Builder realBuilder;

    private RestClient restClient;

    private MockRestServiceServer mockServer;

    private BookingController controller;


    // =========================================================
    // SETUP
    // =========================================================

    @BeforeEach
    void setup() {

        // -----------------------------------------------------
        // Create logged-in user
        // -----------------------------------------------------

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "student",
                        null,
                        List.of()
                )
        );


        // -----------------------------------------------------
        // Create REAL RestClient
        // -----------------------------------------------------

        realBuilder = RestClient.builder();

        mockServer =
                MockRestServiceServer.bindTo(realBuilder).build();

        restClient = realBuilder.build();


        // -----------------------------------------------------
        // Mockito Builder returns REAL RestClient
        // -----------------------------------------------------

        when(clients.build())
                .thenReturn(restClient);


        // -----------------------------------------------------
        // Create controller
        // -----------------------------------------------------

        controller = new BookingController(
                repo,
                clients
        );
    }


    // =========================================================
    // TEST 1 - SUCCESSFUL BOOKING
    // =========================================================

    @Test
    void successfulBooking_shouldBecomeConfirmed() {

        // -----------------------------------------------------
        // Repository
        // -----------------------------------------------------

        Booking savedBooking =
                new Booking(
                        "student",
                        1L,
                        "PENDING_PAYMENT"
                );

        savedBooking.setBookingId(10L);

        when(repo.save(any(Booking.class)))
                .thenReturn(savedBooking);


        // -----------------------------------------------------
        // PACKAGE SERVICE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/1"
                )
        )
        .andExpect(method(HttpMethod.GET))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess(
                        """
                        {
                            "packageId": 1,
                            "destination": "Goa",
                            "price": 5000,
                            "availability": 10
                        }
                        """,
                        MediaType.APPLICATION_JSON
                )
        );


        // -----------------------------------------------------
        // PAYMENT SERVICE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://payment-service/api/payments"
                )
        )
        .andExpect(method(HttpMethod.POST))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess(
                        """
                        {
                            "paymentId": 101,
                            "bookingId": 10,
                            "amount": 5000,
                            "status": "SUCCESS"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                )
        );


        // -----------------------------------------------------
        // Request
        // -----------------------------------------------------

        BookingController.BookingRequest request =
                new BookingController.BookingRequest(1L);


        // -----------------------------------------------------
        // Call controller
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.create(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(200);

        assertThat(savedBooking.getStatus())
                .isEqualTo("CONFIRMED");

        verify(repo, atLeastOnce())
                .save(any(Booking.class));

        mockServer.verify();
    }


    // =========================================================
    // TEST 2 - PACKAGE UNAVAILABLE
    // =========================================================

    @Test
    void packageUnavailable_shouldReturn400() {

        // -----------------------------------------------------
        // Package Service returns availability = 0
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/1"
                )
        )
        .andExpect(method(HttpMethod.GET))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess(
                        """
                        {
                            "packageId": 1,
                            "destination": "Goa",
                            "price": 5000,
                            "availability": 0
                        }
                        """,
                        MediaType.APPLICATION_JSON
                )
        );


        // -----------------------------------------------------
        // Request
        // -----------------------------------------------------

        BookingController.BookingRequest request =
                new BookingController.BookingRequest(1L);


        // -----------------------------------------------------
        // Call controller
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.create(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(400);

        assertThat(response.getBody())
                .isEqualTo("Package is sold out");

        verify(repo, never())
                .save(any(Booking.class));

        mockServer.verify();
    }


    // =========================================================
    // TEST 3 - INVALID PACKAGE
    // =========================================================

    @Test
    void invalidPackage_shouldReturn400() {

        // -----------------------------------------------------
        // Package Service returns empty body
        // body() becomes null
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/999"
                )
        )
        .andExpect(method(HttpMethod.GET))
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
        // Request
        // -----------------------------------------------------

        BookingController.BookingRequest request =
                new BookingController.BookingRequest(999L);


        // -----------------------------------------------------
        // Call controller
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.create(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(400);

        assertThat(response.getBody())
                .isEqualTo("Package not found");

        verify(repo, never())
                .save(any(Booking.class));

        mockServer.verify();
    }


    // =========================================================
    // TEST 4 - PAYMENT FAILURE
    // =========================================================

    @Test
    void paymentFailure_shouldSetPaymentFailed() {

        // -----------------------------------------------------
        // Booking
        // -----------------------------------------------------

        Booking savedBooking =
                new Booking(
                        "student",
                        1L,
                        "PENDING_PAYMENT"
                );

        savedBooking.setBookingId(10L);

        when(repo.save(any(Booking.class)))
                .thenReturn(savedBooking);


        // -----------------------------------------------------
        // PACKAGE SERVICE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://package-service/api/packages/1"
                )
        )
        .andExpect(method(HttpMethod.GET))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess(
                        """
                        {
                            "packageId": 1,
                            "destination": "Goa",
                            "price": 5000,
                            "availability": 10
                        }
                        """,
                        MediaType.APPLICATION_JSON
                )
        );


        // -----------------------------------------------------
        // PAYMENT SERVICE
        // -----------------------------------------------------

        mockServer.expect(
                requestTo(
                        "http://payment-service/api/payments"
                )
        )
        .andExpect(method(HttpMethod.POST))
        .andExpect(
                header(
                        "Authorization",
                        "Bearer test-token"
                )
        )
        .andRespond(
                withSuccess(
                        """
                        {
                            "paymentId": 101,
                            "bookingId": 10,
                            "amount": 5000,
                            "status": "FAILED"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                )
        );


        // -----------------------------------------------------
        // Request
        // -----------------------------------------------------

        BookingController.BookingRequest request =
                new BookingController.BookingRequest(1L);


        // -----------------------------------------------------
        // Call controller
        // -----------------------------------------------------

        ResponseEntity<?> response =
                controller.create(
                        "Bearer test-token",
                        request
                );


        // -----------------------------------------------------
        // VERIFY
        // -----------------------------------------------------

        assertThat(response.getStatusCode().value())
                .isEqualTo(400);

        assertThat(savedBooking.getStatus())
                .isEqualTo("PAYMENT_FAILED");

        verify(repo, atLeastOnce())
                .save(any(Booking.class));

        mockServer.verify();
    }


    // =========================================================
    // CLEANUP
    // =========================================================

    @AfterEach
    void cleanup() {

        SecurityContextHolder.clearContext();
    }
}