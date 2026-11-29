package java4.practice6.domain;

import java.util.Locale;
import java.util.Objects;

public record CourseTitle(String display, String searchKey) {
    public static CourseTitle of(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Название не может быть null");
        }
        String normalized = raw.strip().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
        return new CourseTitle(normalized, normalized.toLowerCase(Locale.ROOT));
    }

    public CourseTitle {
        display = Objects.requireNonNull(display, "display");
        searchKey = Objects.requireNonNull(searchKey, "searchKey");
    }
}
