package az.khazar.giftshop.payment.controller;

import az.khazar.giftshop.payment.dto.ChargeRequest;
import az.khazar.giftshop.payment.dto.ChargeResult;
import az.khazar.giftshop.payment.dto.PaymentResponse;
import az.khazar.giftshop.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private static final BigDecimal SLOW_AMOUNT = new BigDecimal("777");

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> charge(@Valid @RequestBody ChargeRequest request,
                                                  Authentication auth) throws InterruptedException {
        ChargeResult result = service.charge(request, auth.getName());

        // Task 6.1: the payment is already saved (committed), now we answer too late
        if (result.created() && request.amount().compareTo(SLOW_AMOUNT) == 0) {
            log.info("Order {}: amount 777 -> sleeping 3 s before answering", request.orderId());
            Thread.sleep(3000);
        }

        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.payment());
    }

    @PostMapping("/{id}/refund")
    public PaymentResponse refund(@PathVariable Long id) {
        return service.refund(id);
    }

    @PostMapping("/order/{orderId}/refund")
    public ResponseEntity<?> refundByOrder(@PathVariable Long orderId) {
        return service.refundByOrder(orderId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(Map.of("orderId", orderId, "status", "NOTHING_TO_REFUND")));
    }
}
