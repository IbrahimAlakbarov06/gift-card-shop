package az.khazar.giftshop.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // owner = username from the JWT, never from the request body (Task 8.1)
    @Column(nullable = false)
    private String customer;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private Long paymentId;

    private String failureReason;

    private LocalDateTime updatedAt;

    protected Order() {
    }

    public Order(String customer, String customerEmail, BigDecimal amount) {
        this.customer = customer;
        this.customerEmail = customerEmail;
        this.amount = amount;
        this.status = OrderStatus.PENDING;
    }

    public void markPaid(Long paymentId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order " + id + " cannot be paid in status " + status);
        }
        this.paymentId = paymentId;
        this.status = OrderStatus.PAID;
    }

    public void complete() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Order " + id + " cannot be completed in status " + status);
        }
        this.status = OrderStatus.COMPLETED;
    }

    public void cancel(String reason) {
        this.status = OrderStatus.CANCELLED;
        this.failureReason = reason;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
