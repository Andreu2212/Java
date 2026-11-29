package java4.practice6.domain;

import java.time.Instant;

public final class PricingService {
    public Money priceFor(CourseOffering offering, Instant purchaseTime, EarlyBirdPolicy policy) {
        if (policy != null && policy.appliesAt(purchaseTime)) {
            return policy.apply(offering.basePrice());
        }
        return offering.basePrice();
    }
}
