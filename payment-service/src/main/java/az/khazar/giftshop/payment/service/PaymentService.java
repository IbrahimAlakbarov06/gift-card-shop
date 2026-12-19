package az.khazar.giftshop.payment.service;

import az.khazar.giftshop.payment.dto.ChargeRequest;
import az.khazar.giftshop.payment.dto.ChargeResult;
import az.khazar.giftshop.payment.dto.PaymentResponse;
import az.khazar.giftshop.payment.entity.Payment;
import az.khazar.giftshop.payment.entity.PaymentStatus;
import az.khazar.giftshop.payment.exception.PaymentDeclinedException;
import az.khazar.giftshop.payment.exception.PaymentNotFoundException;
import az.khazar.giftshop.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final BigDecimal LIMIT = new BigDecimal("1000");

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ChargeResult charge(ChargeRequest request, String payer) {
        // idempotency: the same order is never charged twice
        Optional<Payment> existing = repository.findByOrderId(request.orderId());
        if (existing.isPresent()) {
            log.info("Order {}: already charged, returning payment {}", request.orderId(), existing.get().getId());
            return new ChargeResult(PaymentResponse.from(existing.get()), false);
        }

        // test rule: more than 1000 is declined, nothing is saved
        if (request.amount().compareTo(LIMIT) > 0) {
            log.info("Order {}: amount {} declined", request.orderId(), request.amount());
            throw new PaymentDeclinedException("Payment declined: amount " + request.amount() + " is above " + LIMIT);
        }

        Payment payment = repository.save(new Payment(request.orderId(), request.amount(), payer));
        log.info("Order {}: CHARGED {} AZN, payment {}, payer {}", request.orderId(), request.amount(),
                payment.getId(), payer);
        return new ChargeResult(PaymentResponse.from(payment), true);
    }

    @Transactional
    public PaymentResponse refund(Long paymentId) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
        return refund(payment);
    }

    /** Safety refund after a timeout: we may not know the payment id, only the order id. */
    @Transactional
    public Optional<PaymentResponse> refundByOrder(Long orderId) {
        return repository.findByOrderId(orderId).map(this::refund);
    }

    private PaymentResponse refund(Payment payment) {
        // a compensation must never fail: a second refund changes nothing
        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            log.info("Payment {}: already REFUNDED, nothing to do", payment.getId());
        } else {
            payment.refund();
            log.info("Payment {} (order {}): REFUNDED", payment.getId(), payment.getOrderId());
        }
        return PaymentResponse.from(payment);
    }
}
