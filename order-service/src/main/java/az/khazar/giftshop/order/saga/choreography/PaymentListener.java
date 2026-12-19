package az.khazar.giftshop.order.saga.choreography;

import az.khazar.giftshop.order.client.dto.PaymentResponse;
import az.khazar.giftshop.order.entity.Order;
import az.khazar.giftshop.order.repository.OrderRepository;
import az.khazar.giftshop.order.saga.PaymentStep;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.OrderCreated;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.PaymentCompleted;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.PaymentFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

/** "Payment step": reacts to OrderCreated, publishes PaymentCompleted or PaymentFailed. */
@Component
public class PaymentListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentListener.class);

    private final OrderRepository orders;
    private final PaymentStep paymentStep;
    private final ApplicationEventPublisher events;

    public PaymentListener(OrderRepository orders, PaymentStep paymentStep, ApplicationEventPublisher events) {
        this.orders = orders;
        this.paymentStep = paymentStep;
        this.events = events;
    }

    @EventListener
    public void on(OrderCreated event) {
        Order order = orders.findById(event.orderId()).orElseThrow();
        PaymentResponse payment;
        try {
            payment = paymentStep.charge(order);
        } catch (RestClientException e) {
            log.warn("[choreography] Order {}: payment failed", order.getId());
            events.publishEvent(new PaymentFailed(order.getId(), "Payment failed"));
            return;
        }
        order.markPaid(payment.paymentId());
        orders.save(order);
        log.info("[choreography] Order {}: payment charged, id {}", order.getId(), payment.paymentId());
        events.publishEvent(new PaymentCompleted(order.getId()));
    }
}
