package java4.practice1;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Задание 7. Контрастные контракты ошибок.
 */
class ErrorAsValueTest {

    @Test
    void findCourseReturnsEmptyOptionalWhenCourseDoesNotExist() {
        CourseCatalog catalog = new CourseCatalog();

        assertTrue(catalog.findCourse(CourseCode.of("JAVA-999")).isEmpty());
    }

    @Test
    void parseCourseReturnsFailureWithCauseForMalformedNumber() {
        CourseCatalog catalog = new CourseCatalog();

        Result<Course> result = catalog.parseCourse("JAVA-102;Bad;BEGINNER;oops;100.00");

        assertFalse(result.isOk());
        Result.Err<Course> error = (Result.Err<Course>) result;
        assertEquals("PARSE_ERROR", error.code());
        assertInstanceOf(NumberFormatException.class, error.cause());
    }

    @Test
    void parseCourseReturnsSuccessForValidLine() {
        CourseCatalog catalog = new CourseCatalog();

        Result<Course> result = catalog.parseCourse("JAVA-103;JDBC;INTERMEDIATE;60;15000.00");

        assertTrue(result.isOk());
        assertEquals("JAVA-103", ((Result.Ok<Course>) result).value().code().value());
    }

    @Test
    void calculatePriceRejectsInvalidDiscountAsProgrammingError() {
        CourseCatalog catalog = new CourseCatalog();

        assertThrows(IllegalArgumentException.class,
                () -> catalog.calculatePrice(course(), new BigDecimal("120")));
    }

    @Test
    void calculatePriceRoundsToKopecks() {
        CourseCatalog catalog = new CourseCatalog();

        BigDecimal price = catalog.calculatePrice(course(), new BigDecimal("10"));

        assertEquals(new BigDecimal("9000.00"), price);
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
