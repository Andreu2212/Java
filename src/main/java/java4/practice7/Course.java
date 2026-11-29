package java4.practice7;

import java.util.Objects;

public record Course(String code, String title, int durationHours, String level) {
    public Course {
        code = Objects.requireNonNull(code, "code").trim().toUpperCase();
        title = Objects.requireNonNull(title, "title").trim();
        level = Objects.requireNonNull(level, "level").trim().toUpperCase();
        if (code.isBlank() || title.isBlank() || level.isBlank()) {
            throw new IllegalArgumentException("Поля курса не могут быть пустыми");
        }
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Длительность должна быть положительной");
        }
    }
}
