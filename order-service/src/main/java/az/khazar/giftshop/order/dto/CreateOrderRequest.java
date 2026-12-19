package az.khazar.giftshop.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank(message = "customerEmail must not be empty")
        @Email(message = "customerEmail must be a valid e-mail")
        String customerEmail,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        BigDecimal amount) {
}
