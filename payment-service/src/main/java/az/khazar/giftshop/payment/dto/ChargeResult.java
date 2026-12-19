package az.khazar.giftshop.payment.dto;

/** created = false means the payment already existed (idempotent repeat). */
public record ChargeResult(PaymentResponse payment, boolean created) {
}
