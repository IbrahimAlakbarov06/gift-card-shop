package az.khazar.giftshop.order.saga.choreography;

/** Events of the choreography version (Task 10). Each one carries only the order id. */
public final class OrderEvents {

    private OrderEvents() {
    }

    public record OrderCreated(Long orderId) {
    }

    public record PaymentCompleted(Long orderId) {
    }

    public record PaymentFailed(Long orderId, String reason) {
    }
}
