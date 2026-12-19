package az.khazar.giftshop.order.saga.choreography;

import az.khazar.giftshop.order.client.NotificationClient;
import az.khazar.giftshop.order.client.PaymentClient;
import az.khazar.giftshop.order.entity.Order;
import az.khazar.giftshop.order.repository.OrderRepository;
import az.khazar.giftshop.order.saga.PlaceOrderSaga;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.PaymentCompleted;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.PaymentFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

/** Reacts to the payment result: sends the code, or cancels / refunds. */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final OrderRepository orders;
    private final NotificationClient notifications;
    private final PaymentClient payments;

    public NotificationListener(OrderRepository orders, NotificationClient notifications, PaymentClient payments) {
        this.orders = orders;
        this.notifications = notifications;
        this.payments = payments;
    }

    @EventListener
    public void on(PaymentCompleted event) {
        Order order = orders.findById(event.orderId()).orElseThrow();
        try {
            notifications.sendCode(order.getId(), order.getCustomerEmail());
            order.complete();
            log.info("[choreography] Order {}: code sent, COMPLETED", order.getId());
        } catch (RestClientException e) {
            try {
                payments.refund(order.getPaymentId());
                log.info("[choreography] Order {}: payment {} refunded", order.getId(), order.getPaymentId());
            } catch (RestClientException refundError) {
                log.error("[choreography] Order {}: refund failed, fix by hand", order.getId());
            }
            order.cancel(PlaceOrderSaga.CODE_NOT_SENT);
            log.info("[choreography] Order {}: CANCELLED", order.getId());
        }
        orders.save(order);
    }

    @EventListener
    public void on(PaymentFailed event) {
        Order order = orders.findById(event.orderId()).orElseThrow();
        order.cancel(event.reason());
        orders.save(order);
        log.info("[choreography] Order {}: CANCELLED ({})", order.getId(), event.reason());
    }
}
