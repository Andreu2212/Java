package java4.practice1;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static java4.practice1.EnrollmentRejectedException.ReasonCode.ALREADY_ENROLLED;
import static java4.practice1.EnrollmentRejectedException.ReasonCode.COURSE_FULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Задание 11. assertThrows и неизменность состояния после отказа.
 */
class EnrollmentStateAfterFailureTest {

    @Test
    void fullCourseRejectionDoesNotChangeEnrolledCount() throws EnrollmentRejectedException {
        EnrollmentService service = new EnrollmentService(1);
        Course course = course();
        service.enroll(course, "S-1", true);

        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(course, "S-2", true));

        assertEquals(COURSE_FULL, exception.getReasonCode());
        assertEquals("JAVA-101", exception.getCourseId());
        assertEquals(1, service.enrolledCount(course.code()));
    }

    @Test
    void duplicateEnrollmentRejectionDoesNotChangeEnrolledCount() throws EnrollmentRejectedException {
        EnrollmentService service = new EnrollmentService(5);
        Course course = course();
        service.enroll(course, "S-1", true);

        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(course, "S-1", true));

        assertEquals(ALREADY_ENROLLED, exception.getReasonCode());
        assertEquals(1, service.enrolledCount(course.code()));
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
