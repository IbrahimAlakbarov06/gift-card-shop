package az.khazar.giftshop.order.client;

import az.khazar.giftshop.order.client.dto.NotificationResponse;
import az.khazar.giftshop.order.client.dto.SendCodeRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotificationClient {

    private final RestClient rest;

    public NotificationClient(@Value("${app.notification.url}") String notificationUrl) {
        this.rest = RestClient.create(notificationUrl);
    }

    public NotificationResponse sendCode(Long orderId, String email) {
        return rest.post().uri("/api/notifications")
                .body(new SendCodeRequest(orderId, email))
                .retrieve()
                .body(NotificationResponse.class);
    }
}
