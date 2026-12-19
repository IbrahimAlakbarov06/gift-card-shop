package az.khazar.giftshop.notification.service;

import az.khazar.giftshop.notification.dto.NotificationResponse;
import az.khazar.giftshop.notification.dto.SendCodeRequest;
import az.khazar.giftshop.notification.entity.Notification;
import az.khazar.giftshop.notification.exception.MailServerDownException;
import az.khazar.giftshop.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Optional;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public NotificationResponse sendCode(SendCodeRequest request) {
        // idempotency: the same order always gets the same code
        Optional<Notification> existing = repository.findByOrderId(request.orderId());
        if (existing.isPresent()) {
            log.info("Order {}: code already sent, returning {}", request.orderId(), existing.get().getCode());
            return NotificationResponse.from(existing.get());
        }

        // Task 2.2: simulated broken mail server, nothing is saved
        if (request.email().endsWith("@fail.test")) {
            log.warn("Order {}: mail server down for {}", request.orderId(), request.email());
            throw new MailServerDownException(request.email());
        }

        String code = newCode();
        repository.save(new Notification(request.orderId(), request.email(), code));
        log.info("Code {} sent to {}", code, request.email());
        return new NotificationResponse(request.orderId(), request.email(), code);
    }

    // GIFT-7F3K-92QA
    private String newCode() {
        return "GIFT-" + randomPart() + "-" + randomPart();
    }

    private String randomPart() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
