package java4.practice1;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Простой сервис зачисления с ограничением мест и проверкой prerequisites.
 */
public final class EnrollmentService {

    private final int capacity;
    private final Map<CourseCode, Set<String>> enrollments = new HashMap<>();

    public EnrollmentService(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    /**
     * Пытается зачислить студента.
     *
     * <p>Все проверки выполняются до изменения состояния. Поэтому отказ не
     * добавляет студента и не создаёт пустую запись в реестре.</p>
     */
    public void enroll(Course course, String studentId, boolean prerequisiteMet)
            throws EnrollmentRejectedException {
        Objects.requireNonNull(course, "course");
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be blank");
        }
        if (!prerequisiteMet) {
            throw new EnrollmentRejectedException(
                    studentId, course.code().value(), EnrollmentRejectedException.ReasonCode.PREREQUISITE_NOT_MET);
        }

        Set<String> students = enrollments.get(course.code());
        if (students != null && students.contains(studentId)) {
            throw new EnrollmentRejectedException(
                    studentId, course.code().value(), EnrollmentRejectedException.ReasonCode.ALREADY_ENROLLED);
        }

        int currentSize = students == null ? 0 : students.size();
        if (currentSize >= capacity) {
            throw new EnrollmentRejectedException(
                    studentId, course.code().value(), EnrollmentRejectedException.ReasonCode.COURSE_FULL);
        }

        if (students == null) {
            students = new HashSet<>();
            enrollments.put(course.code(), students);
        }
        students.add(studentId);
    }

    public int enrolledCount(CourseCode code) {
        Set<String> students = enrollments.get(code);
        return students == null ? 0 : students.size();
    }

    public Set<String> studentsOf(CourseCode code) {
        Set<String> students = enrollments.get(code);
        return students == null ? Set.of() : Set.copyOf(students);
    }
}
