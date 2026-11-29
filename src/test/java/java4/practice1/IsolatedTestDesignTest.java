package java4.practice1;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Задание 12. Тесты не зависят от порядка выполнения, static state, текущей
 * директории и точного полного текста toString.
 */
class IsolatedTestDesignTest {

    @Test
    void freshFixtureKeepsTestIndependentFromExecutionOrder() throws EnrollmentRejectedException {
        EnrollmentService service = new EnrollmentService(2);

        service.enroll(course(), "S-1", true);

        assertEquals(1, service.enrolledCount(CourseCode.of("JAVA-101")));
    }

    @Test
    void assertionsReadFieldsInsteadOfExactToStringText() {
        Course course = course();

        assertEquals(CourseCode.of("JAVA-101"), course.code());
        assertEquals(40, course.durationHours());
        assertTrue(course.toString().contains("JAVA-101"));
    }

    private static Course course() {
        return new Course(
                CourseCode.of("JAVA-101"),
                "Основы Java",
                CourseLevel.BEGINNER,
                40,
                new BigDecimal("10000.00"));
    }
}
