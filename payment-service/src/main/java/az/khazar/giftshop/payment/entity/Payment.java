package az.khazar.giftshop.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the order id is the idempotency key: one order -> one payment
    @Column(unique = true, nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    // who paid, taken from the forwarded JWT (sub)
    private String payer;

    private LocalDateTime createdAt;

    protected Payment() {
    }

    public Payment(Long orderId, BigDecimal amount, String payer) {
        this.orderId = orderId;
        this.amount = amount;
        this.payer = payer;
        this.status = PaymentStatus.CHARGED;
        this.createdAt = LocalDateTime.now();
    }

    public void refund() {
        this.status = PaymentStatus.REFUNDED;
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getPayer() {
        return payer;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
