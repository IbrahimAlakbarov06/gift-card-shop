package az.khazar.giftshop.notification.dto;

import az.khazar.giftshop.notification.entity.Notification;

public record NotificationResponse(Long orderId, String email, String code) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getOrderId(), n.getEmail(), n.getCode());
    }
}
