package az.khazar.giftshop.order.client;

import az.khazar.giftshop.order.client.dto.ChargeRequest;
import az.khazar.giftshop.order.client.dto.PaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class PaymentClient {

    private final RestClient rest;

    public PaymentClient(@Value("${app.payment.url}") String paymentUrl,
                         @Value("${app.payment.read-timeout}") Duration readTimeout) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(readTimeout);           // Task 6.1: 2 seconds
        this.rest = RestClient.builder().baseUrl(paymentUrl).requestFactory(factory).build();
    }

    public PaymentResponse charge(Long orderId, BigDecimal amount) {
        return rest.post().uri("/api/payments")
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .body(new ChargeRequest(orderId, amount))
                .retrieve()
                .body(PaymentResponse.class);
    }

    public PaymentResponse refund(Long paymentId) {
        return rest.post().uri("/api/payments/{id}/refund", paymentId)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve()
                .body(PaymentResponse.class);
    }

    /** Used after a timeout, when we do not know the payment id. */
    public void refundByOrder(Long orderId) {
        rest.post().uri("/api/payments/order/{orderId}/refund", orderId)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve()
                .toBodilessEntity();
    }

    // Task 9.1: forward the user's own token (JwtAuthFilter keeps it as credentials)
    private String bearer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return "Bearer " + auth.getCredentials();
    }
}
