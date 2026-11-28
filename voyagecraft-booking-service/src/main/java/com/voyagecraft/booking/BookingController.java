package com.voyagecraft.booking;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository repo;
    private final RestClient.Builder clients;
   
    public BookingController(
            BookingRepository r,
            RestClient.Builder c) {

        repo = r;
        clients = c;
    }

    @PostMapping
    ResponseEntity<?> create(
            @RequestHeader(value ="Authorization", required = false)
            String authorization,
            @RequestBody BookingRequest r) {

        try {

            // Get logged-in user from JWT
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String userId = authentication.getName();

            // Get package details from Package Service
            PackageResponse pkg = clients.build()
                    .get()
                    .uri("http://package-service/api/packages/{id}",
                            r.packageId())
                    .header("Authorization", authorization)
                    .retrieve()
                    .body(PackageResponse.class);

            if (pkg == null) {
                return ResponseEntity.badRequest()
                        .body("Package not found");
            }

            // Check package availability
            if (pkg.availability() <= 0) {
                return ResponseEntity.badRequest()
                        .body("Package is sold out");
            }

            // Create booking using user from JWT
            Booking b = repo.save(
                    new Booking(
                            userId,
                            r.packageId(),
                            "PENDING_PAYMENT"
                    )
            );

            // Use actual package price
            double amount = pkg.price();

            // Call Payment Service
            PaymentResponse p = clients.build()
                    .post()
                    .uri("http://payment-service/api/payments")
                    .header("Authorization", authorization)
                    .body(new PaymentRequest(
                            b.getBookingId(),
                            r.packageId(),
                            amount
                    ))
                    .retrieve()
                    .body(PaymentResponse.class);

            // Payment successful
            if (p != null && "SUCCESS".equals(p.status())) {

                b.setStatus("CONFIRMED");
                repo.save(b);


                return ResponseEntity.ok(b);
            }

            // Payment failed
            b.setStatus("PAYMENT_FAILED");
            repo.save(b);

            return ResponseEntity.badRequest().body(b);

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Booking orchestration failed",
                            "error",
                            e.getMessage()
                    ));
        }
    }

    @GetMapping
    public List<Booking> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<Booking> get(@PathVariable Long id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }

    // Request from frontend
    public record BookingRequest(Long packageId) {}

    // Package details received from Package Service
    public record PackageResponse(
            Long packageId,
            String destination,
            double price,
            int availability
    ) {}

    // Request sent to Payment Service
    public record PaymentRequest(
            Long bookingId,
            Long packageId,
            double amount
    ) {}

    // Response received from Payment Service
    public record PaymentResponse(
            Long paymentId,
            Long bookingId,
            double amount,
            String status
    ) {}
}