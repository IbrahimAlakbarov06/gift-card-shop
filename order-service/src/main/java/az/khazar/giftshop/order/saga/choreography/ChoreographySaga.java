package az.khazar.giftshop.order.saga.choreography;

import az.khazar.giftshop.order.dto.CreateOrderRequest;
import az.khazar.giftshop.order.entity.Order;
import az.khazar.giftshop.order.repository.OrderRepository;
import az.khazar.giftshop.order.saga.choreography.OrderEvents.OrderCreated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Same saga without a central orchestrator: we only publish OrderCreated, the listeners do the rest.
 * Spring events are synchronous, so when publishEvent returns the order already has its final status.
 */
@Service
public class ChoreographySaga {

    private static final Logger log = LoggerFactory.getLogger(ChoreographySaga.class);

    private final OrderRepository orders;
    private final ApplicationEventPublisher events;

    public ChoreographySaga(OrderRepository orders, ApplicationEventPublisher events) {
        this.orders = orders;
        this.events = events;
    }

    public Order start(CreateOrderRequest request, String customer) {
        Order order = orders.save(new Order(customer, request.customerEmail(), request.amount()));
        log.info("[choreography] Order {}: saved as PENDING, publishing OrderCreated", order.getId());
        events.publishEvent(new OrderCreated(order.getId()));
        return orders.findById(order.getId()).orElseThrow();
    }
}
