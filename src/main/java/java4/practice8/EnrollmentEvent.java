package java4.practice8;

import java.util.Objects;

public record EnrollmentEvent(String studentId, String courseCode, String level, boolean completed) {
    public EnrollmentEvent {
        studentId = Objects.requireNonNull(studentId, "studentId").trim();
        courseCode = Objects.requireNonNull(courseCode, "courseCode").trim().toUpperCase();
        level = Objects.requireNonNull(level, "level").trim().toUpperCase();
        if (studentId.isBlank() || courseCode.isBlank() || level.isBlank()) {
            throw new IllegalArgumentException("Поля события не могут быть пустыми");
        }
    }
}
