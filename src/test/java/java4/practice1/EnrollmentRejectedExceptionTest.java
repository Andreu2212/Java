package java4.practice1;

import org.junit.jupiter.api.Test;

import static java4.practice1.EnrollmentRejectedException.ReasonCode.COURSE_FULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Задание 3. Проверка полей, причины и отсутствия лишних данных в тексте.
 */
class EnrollmentRejectedExceptionTest {

    @Test
    void messageAndToStringDoNotExposeStudentIdAndCauseIsPreserved() {
        IllegalStateException cause = new IllegalStateException("capacity=0");

        EnrollmentRejectedException exception = new EnrollmentRejectedException(
                "S-42", "JAVA-101", COURSE_FULL, cause);

        assertEquals("JAVA-101", exception.getCourseId());
        assertEquals(COURSE_FULL, exception.getReasonCode());
        assertSame(cause, exception.getCause());
        assertFalse(exception.getMessage().contains("S-42"));
        assertFalse(exception.toString().contains("S-42"));
    }
}
