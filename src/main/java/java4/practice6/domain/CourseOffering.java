package java4.practice6.domain;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

public record CourseOffering(
        String code,
        String title,
        Money basePrice,
        ZoneId organizerZone,
        Instant start,
        Instant end,
        int sessions
) {
    public CourseOffering {
        code = Objects.requireNonNull(code, "code").trim().toUpperCase();
        title = Objects.requireNonNull(title, "title").trim();
        Objects.requireNonNull(basePrice, "basePrice");
        Objects.requireNonNull(organizerZone, "organizerZone");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Конец должен быть позже начала");
        }
        if (sessions < 1) {
            throw new IllegalArgumentException("Количество занятий должно быть положительным");
        }
    }

    public ZonedDateTime startInOrganizerZone() {
        return start.atZone(organizerZone);
    }

    public ZonedDateTime endInOrganizerZone() {
        return end.atZone(organizerZone);
    }
}
