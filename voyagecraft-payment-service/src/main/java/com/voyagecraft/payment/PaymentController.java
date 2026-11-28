package com.voyagecraft.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository repo;
    private final RestClient.Builder clients;

    public PaymentController(
            PaymentRepository r,
            RestClient.Builder c) {
        repo = r;
        clients = c;
    }

    @PostMapping
    ResponseEntity<?> pay(
            @RequestHeader(value = "Authorization", required = false)
            String authorization,
            @RequestBody PaymentRequest r) {

        try {

            clients.build()
                    .put()
                    .uri(
                            "http://package-service/api/packages/{id}/reserve",
                            r.packageId()
                    )
                    .header("Authorization", authorization)
                    .retrieve()
                    .toBodilessEntity();

            return ResponseEntity.ok(
                    repo.save(
                            new Payment(
                                    r.bookingId(),
                                    r.amount(),
                                    "SUCCESS"
                            )
                    )
            );

        } catch (Exception e) {

            Payment p = repo.save(
                    new Payment(
                            r.bookingId(),
                            r.amount(),
                            "FAILED"
                    )
            );

            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "payment",
                                    p,
                                    "message",
                                    "Payment failed or package unavailable"
                            )
                    );
        }
    }

    @GetMapping
    public List<Payment> all() {
        return repo.findAll();
    }

    public record PaymentRequest(
            Long bookingId,
            Long packageId,
            double amount
    ) {
    }
}