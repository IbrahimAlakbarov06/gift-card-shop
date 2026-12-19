package az.khazar.giftshop.order.client.dto;

public record SendCodeRequest(Long orderId, String email) {
}
