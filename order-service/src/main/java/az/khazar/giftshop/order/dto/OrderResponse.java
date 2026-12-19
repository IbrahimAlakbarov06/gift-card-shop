package az.khazar.giftshop.order.dto;

import az.khazar.giftshop.order.entity.Order;

import java.math.BigDecimal;

public record OrderResponse(Long id, String customer, BigDecimal amount, String status,
                            Long paymentId, String failureReason) {

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomer(), o.getAmount(), o.getStatus().name(),
                o.getPaymentId(), o.getFailureReason());
    }
}
