package java4.practice1;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Задание 8. Первый тест по AAA.
 */
class CourseCompleteHoursTest {

    @Test
    void completingFiveHoursOnFreshCourseIncrementsCompletedHours() {
        // Arrange: курс длительностью 40 часов, пройдено 0 часов.
        Course course = new Course(
                CourseCode.of("JAVA-101"),
                "Основы Java",
                CourseLevel.BEGINNER,
                40,
                new BigDecimal("10000.00"));

        // Act: отмечаем 5 пройденных часов.
        course.completeHours(5);

        // Assert: изменён только счётчик пройденных часов.
        assertEquals(5, course.completedHours());
    }
}
