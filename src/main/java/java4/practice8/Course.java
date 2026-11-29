package java4.practice8;

import java.util.List;
import java.util.Objects;

public record Course(String code, String title, String level, int durationHours, List<String> topics) {
    public Course {
        code = Objects.requireNonNull(code, "code").trim().toUpperCase();
        title = Objects.requireNonNull(title, "title").trim();
        level = Objects.requireNonNull(level, "level").trim().toUpperCase();
        topics = List.copyOf(Objects.requireNonNull(topics, "topics"));
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Длительность должна быть положительной");
        }
    }
}
