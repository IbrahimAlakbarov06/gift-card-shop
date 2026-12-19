package az.khazar.giftshop.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // one order -> one gift card code (idempotency key)
    @Column(unique = true, nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String code;

    private LocalDateTime sentAt;

    protected Notification() {
    }

    public Notification(Long orderId, String email, String code) {
        this.orderId = orderId;
        this.email = email;
        this.code = code;
        this.sentAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getEmail() {
        return email;
    }

    public String getCode() {
        return code;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
