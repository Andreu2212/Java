package java4.practice6.domain;

import java.time.Instant;
import java.util.Objects;

public record Purchase(String studentId, CourseOffering offering, Money paid, Instant purchasedAt) {
    public Purchase {
        studentId = Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(offering, "offering");
        Objects.requireNonNull(paid, "paid");
        Objects.requireNonNull(purchasedAt, "purchasedAt");
    }
}
