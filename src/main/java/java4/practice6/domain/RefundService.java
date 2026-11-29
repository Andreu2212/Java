package java4.practice6.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

public final class RefundService {
    public Money refund(Purchase purchase, Instant now) {
        CourseOffering offering = purchase.offering();
        if (now.isBefore(offering.start())) {
            return purchase.paid();
        }
        if (!now.isBefore(offering.end())) {
            return Money.zero(purchase.paid().currency());
        }

        long totalMillis = Duration.between(offering.start(), offering.end()).toMillis();
        long elapsedMillis = Duration.between(offering.start(), now).toMillis();
        double elapsedFraction = (double) elapsedMillis / totalMillis;
        int completedSessions = (int) Math.floor(elapsedFraction * offering.sessions());
        int remainingSessions = Math.max(0, offering.sessions() - completedSessions);
        return purchase.paid()
                .multiply(BigDecimal.valueOf(remainingSessions))
                .multiply(BigDecimal.ONE.divide(BigDecimal.valueOf(offering.sessions()), 10, RoundingMode.HALF_UP));
    }
}
