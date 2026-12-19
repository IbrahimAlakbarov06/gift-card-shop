package az.khazar.giftshop.order.service;

import az.khazar.giftshop.order.entity.Order;
import az.khazar.giftshop.order.exception.OrderNotFoundException;
import az.khazar.giftshop.order.repository.OrderRepository;
import az.khazar.giftshop.order.saga.PlaceOrderSaga;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final PlaceOrderSaga saga;

    public OrderService(OrderRepository orders, PlaceOrderSaga saga) {
        this.orders = orders;
        this.saga = saga;
    }

    /** Task 8.2: only the owner or an admin may read an order. */
    public Order getOrder(Long id, Authentication auth) {
        Order order = orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !order.getCustomer().equals(auth.getName())) {
            throw new AccessDeniedException("Not your order");
        }
        return order;
    }

    public List<Order> all() {
        return orders.findAll();
    }

    /** Task 8.3: manual refund by an admin. */
    public Order refundByAdmin(Long id) {
        Order order = orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getPaymentId() != null) {
            saga.refund(order);
        }
        order.cancel("Refunded by admin");
        return orders.save(order);
    }
}
