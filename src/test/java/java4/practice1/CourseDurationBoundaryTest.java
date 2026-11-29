package java4.practice1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Задание 9. Граничные значения длительности курса.
 */
class CourseDurationBoundaryTest {

    @ParameterizedTest(name = "duration={0}, accepted={1}")
    @CsvSource({
            "0,false",
            "1,true",
            "300,true",
            "301,false"
    })
    void durationBoundaryIsEnforced(int hours, boolean accepted) {
        if (accepted) {
            assertEquals(hours, courseWithDuration(hours).durationHours());
        } else {
            assertThrows(IllegalArgumentException.class, () -> courseWithDuration(hours));
        }
    }

    @Test
    void ordinaryExampleAloneDoesNotCoverContractEdges() {
        // Обычное значение 40 проходит, но не проверяет min/max и их соседей.
        assertEquals(40, courseWithDuration(40).durationHours());
    }

    private static Course courseWithDuration(int hours) {
        return new Course(
                CourseCode.of("JAVA-101"),
                "Основы Java",
                CourseLevel.BEGINNER,
                hours,
                new BigDecimal("10000.00"));
    }
}
