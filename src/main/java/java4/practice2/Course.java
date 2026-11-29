package java4.practice2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Course(
        String code,
        String title,
        Level level,
        int durationHours,
        BigDecimal price
) {
    public enum Level {
        BEGINNER,
        INTERMEDIATE,
        ADVANCED
    }

    public Course {
        code = Objects.requireNonNull(code, "code").trim().toUpperCase();
        title = Objects.requireNonNull(title, "title").trim();
        Objects.requireNonNull(level, "level");
        if (code.isBlank()) {
            throw new IllegalArgumentException("Код курса не может быть пустым");
        }
        if (title.isBlank()) {
            throw new IllegalArgumentException("Название курса не может быть пустым");
        }
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Длительность должна быть положительной");
        }
        price = Objects.requireNonNull(price, "price").setScale(2, RoundingMode.HALF_UP);
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
    }

    public String shortInfo() {
        return code + " — " + title;
    }
}
