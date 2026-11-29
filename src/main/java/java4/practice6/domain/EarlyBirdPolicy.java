package java4.practice6.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record EarlyBirdPolicy(Instant deadline, BigDecimal discountPercent) {
    public EarlyBirdPolicy {
        Objects.requireNonNull(deadline, "deadline");
        Objects.requireNonNull(discountPercent, "discountPercent");
        if (discountPercent.signum() < 0 || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от 0 до 100 процентов");
        }
    }

    public boolean appliesAt(Instant instant) {
        return !instant.isAfter(deadline);
    }

    public Money apply(Money basePrice) {
        Money discount = basePrice.percentage(discountPercent);
        return basePrice.subtract(discount);
    }
}
