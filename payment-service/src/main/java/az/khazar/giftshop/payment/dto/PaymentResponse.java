package az.khazar.giftshop.payment.dto;

import az.khazar.giftshop.payment.entity.Payment;

public record PaymentResponse(Long paymentId, Long orderId, String status, String payer) {

    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrderId(), p.getStatus().name(), p.getPayer());
    }
}
