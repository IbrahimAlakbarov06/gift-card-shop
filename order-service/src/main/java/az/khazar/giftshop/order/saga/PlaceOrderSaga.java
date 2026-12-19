package az.khazar.giftshop.order.saga;

import az.khazar.giftshop.order.client.NotificationClient;
import az.khazar.giftshop.order.client.PaymentClient;
import az.khazar.giftshop.order.client.dto.NotificationResponse;
import az.khazar.giftshop.order.client.dto.PaymentResponse;
import az.khazar.giftshop.order.dto.CreateOrderRequest;
import az.khazar.giftshop.order.entity.Order;
import az.khazar.giftshop.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

/**
 * Orchestrated saga:
 *   T1 save PENDING -> T2 charge payment -> T3 send gift card code -> COMPLETED
 *   T2 fails -> C1 cancel order
 *   T3 fails -> C2 refund payment -> C1 cancel order   (compensations in reverse order)
 *
 * No @Transactional on run(): every step is saved on its own, because a DB transaction
 * cannot cover HTTP calls to other services and must not stay open while we wait for them.
 */
@Service
public class PlaceOrderSaga {

    public static final String PAYMENT_FAILED = "Payment failed";
    public static final String CODE_NOT_SENT = "Gift card code could not be sent";

    private static final Logger log = LoggerFactory.getLogger(PlaceOrderSaga.class);

    private final OrderRepository orders;
    private final PaymentStep paymentStep;
    private final PaymentClient payments;
    private final NotificationClient notifications;

    public PlaceOrderSaga(OrderRepository orders, PaymentStep paymentStep,
                          PaymentClient payments, NotificationClient notifications) {
        this.orders = orders;
        this.paymentStep = paymentStep;
        this.payments = payments;
        this.notifications = notifications;
    }

    public Order run(CreateOrderRequest request, String customer) {
        // T1
        Order order = orders.save(new Order(customer, request.customerEmail(), request.amount()));
        log.info("Order {}: saved as PENDING ({} AZN, customer {})", order.getId(), order.getAmount(), customer);

        // T2
        PaymentResponse payment;
        try {
            payment = paymentStep.charge(order);
        } catch (RestClientException e) {
            log.warn("Order {}: payment failed ({})", order.getId(), e.getMessage());
            order.cancel(PAYMENT_FAILED);                                    // C1
            log.info("Order {}: CANCELLED", order.getId());
            return orders.save(order);
        }
        order.markPaid(payment.paymentId());
        order = orders.save(order);
        log.info("Order {}: payment charged, id {}", order.getId(), payment.paymentId());

        // T3
        try {
            NotificationResponse sent = notifications.sendCode(order.getId(), order.getCustomerEmail());
            log.info("Order {}: gift card code {} sent to {}", order.getId(), sent.code(), order.getCustomerEmail());
        } catch (RestClientException e) {
            log.warn("Order {}: sending the code failed ({})", order.getId(), e.getMessage());
            refund(order);                                                    // C2
            order.cancel(CODE_NOT_SENT);                                      // C1
            log.info("Order {}: CANCELLED", order.getId());
            return orders.save(order);
        }

        order.complete();
        log.info("Order {}: COMPLETED", order.getId());
        return orders.save(order);
    }

    public void refund(Order order) {
        try {
            payments.refund(order.getPaymentId());
            log.info("Order {}: payment {} refunded", order.getId(), order.getPaymentId());
        } catch (RestClientException e) {
            log.error("Order {}: refund of payment {} failed ({}), must be retried by hand",
                    order.getId(), order.getPaymentId(), e.getMessage());
        }
    }
}
