package az.khazar.giftshop.order.client.dto;

import java.math.BigDecimal;

public record ChargeRequest(Long orderId, BigDecimal amount) {
}
