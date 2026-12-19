package az.khazar.giftshop.order.controller;

import az.khazar.giftshop.order.dto.OrderResponse;
import az.khazar.giftshop.order.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminController {

    private final OrderService orders;

    public AdminController(OrderService orders) {
        this.orders = orders;
    }

    // protected by the URL rule /api/admin/** -> ROLE_ADMIN (SecurityConfig)
    @GetMapping
    public List<OrderResponse> all() {
        return orders.all().stream().map(OrderResponse::from).toList();
    }

    // protected by a method rule as well
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse refund(@PathVariable Long id) {
        return OrderResponse.from(orders.refundByAdmin(id));
    }
}
