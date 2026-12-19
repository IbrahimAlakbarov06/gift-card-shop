package az.khazar.giftshop.order.controller;

import az.khazar.giftshop.order.dto.CreateOrderRequest;
import az.khazar.giftshop.order.dto.OrderResponse;
import az.khazar.giftshop.order.saga.PlaceOrderSaga;
import az.khazar.giftshop.order.saga.choreography.ChoreographySaga;
import az.khazar.giftshop.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final PlaceOrderSaga saga;
    private final ChoreographySaga choreography;
    private final OrderService orders;

    public OrderController(PlaceOrderSaga saga, ChoreographySaga choreography, OrderService orders) {
        this.saga = saga;
        this.choreography = choreography;
        this.orders = orders;
    }

    // the owner comes from the token (auth.getName()), never from the body
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request, Authentication auth) {
        return OrderResponse.from(saga.run(request, auth.getName()));
    }

    // Task 10 bonus: same saga with application events
    @PostMapping("/choreography")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createWithEvents(@Valid @RequestBody CreateOrderRequest request, Authentication auth) {
        return OrderResponse.from(choreography.start(request, auth.getName()));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id, Authentication auth) {
        return OrderResponse.from(orders.getOrder(id, auth));
    }
}
