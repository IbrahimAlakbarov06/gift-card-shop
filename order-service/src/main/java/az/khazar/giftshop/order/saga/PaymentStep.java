package az.khazar.giftshop.order.saga;

import az.khazar.giftshop.order.client.PaymentClient;
import az.khazar.giftshop.order.client.dto.PaymentResponse;
import az.khazar.giftshop.order.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

/**
 * T2 of the saga: charge the payment.
 * Task 6.2: after a timeout we do not know if the payment was made, so we ask again with the same
 * order id. payment-service is idempotent (Task 1.3), so the second call returns the existing payment.
 */
@Component
public class PaymentStep {

    private static final Logger log = LoggerFactory.getLogger(PaymentStep.class);

    private final PaymentClient payments;
    private final boolean retryOnTimeout;

    public PaymentStep(PaymentClient payments, @Value("${app.saga.retry-on-timeout}") boolean retryOnTimeout) {
        this.payments = payments;
        this.retryOnTimeout = retryOnTimeout;
    }

    /** @throws RestClientException when the payment could not be made */
    public PaymentResponse charge(Order order) {
        try {
            return payments.charge(order.getId(), order.getAmount());
        } catch (ResourceAccessException timeout) {
            if (!retryOnTimeout) {
                throw timeout;
            }
            log.warn("Order {}: payment call timed out or unreachable, asking again in 1 s", order.getId());
            pause();
            try {
                return payments.charge(order.getId(), order.getAmount());
            } catch (RestClientException secondFailure) {
                refundToBeSafe(order);
                throw secondFailure;
            }
        }
    }

    private void refundToBeSafe(Order order) {
        try {
            payments.refundByOrder(order.getId());
            log.info("Order {}: safety refund sent", order.getId());
        } catch (RestClientException e) {
            log.error("Order {}: safety refund failed too ({}), check payment-service by hand",
                    order.getId(), e.getMessage());
        }
    }

    private void pause() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
