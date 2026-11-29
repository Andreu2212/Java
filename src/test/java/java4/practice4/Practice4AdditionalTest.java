package java4.practice4;

import java4.practice1.Course;
import java4.practice1.CourseCode;
import java4.practice1.CourseLevel;
import java4.practice1.EnrollmentRejectedException;
import java4.practice1.EnrollmentService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Practice4AdditionalTest {
    private Course course() {
        return new Course(
                CourseCode.of("JAVA-404"),
                "Надёжность",
                CourseLevel.INTERMEDIATE,
                20,
                new BigDecimal("7900")
        );
    }

    @Test
    void courseCodeRejectsUnexpectedSpacesInside() {
        assertThrows(IllegalArgumentException.class, () -> CourseCode.of("JAVA - 404"));
    }

    @Test
    void courseCodeNormalizesCaseAndOuterSpaces() {
        assertEquals("JAVA-404", CourseCode.of("  java-404  ").value());
    }

    @Test
    void capacityFailureDoesNotEnrollExtraStudent() throws Exception {
        EnrollmentService service = new EnrollmentService(1);
        Course course = course();
        service.enroll(course, "s-1", true);

        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(course, "s-2", true)
        );

        assertEquals(EnrollmentRejectedException.ReasonCode.COURSE_FULL, exception.getReasonCode());
        assertEquals(1, service.enrolledCount(course.code()));
    }

    @Test
    void duplicateEnrollmentDoesNotIncreaseCount() throws Exception {
        EnrollmentService service = new EnrollmentService(2);
        Course course = course();
        service.enroll(course, "s-1", true);

        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(course, "s-1", true)
        );

        assertEquals(EnrollmentRejectedException.ReasonCode.ALREADY_ENROLLED, exception.getReasonCode());
        assertEquals(1, service.enrolledCount(course.code()));
    }

    @Test
    void tryWithResourcesSuppressesBodyFailureWhenCloseFails() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            try (FailingResource resource = new FailingResource()) {
                throw new IllegalStateException("body");
            }
        });

        assertEquals("body", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length);
        assertEquals("close", exception.getSuppressed()[0].getMessage());
    }

    @Test
    void studentsViewIsDefensiveCopy() throws Exception {
        EnrollmentService service = new EnrollmentService(2);
        Course course = course();
        service.enroll(course, "s-1", true);

        var students = service.studentsOf(course.code());
        assertThrows(UnsupportedOperationException.class, () -> students.add("s-2"));
        assertTrue(service.studentsOf(course.code()).contains("s-1"));
    }

    static final class FailingResource implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("close");
        }
    }
}
