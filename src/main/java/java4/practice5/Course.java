package java4.practice5;

import java.util.Objects;

public record Course(String code, String title, int durationHours) {
    public Course {
        code = Objects.requireNonNull(code, "code").trim().toUpperCase();
        title = Objects.requireNonNull(title, "title").trim();
        if (code.isBlank() || title.isBlank()) {
            throw new IllegalArgumentException("Код и название курса обязательны");
        }
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Длительность должна быть положительной");
        }
    }
}
