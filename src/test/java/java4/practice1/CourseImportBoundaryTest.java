package java4.practice1;

import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Задание 6. Граница перевода NumberFormatException в CourseImportException.
 */
class CourseImportBoundaryTest {

    @Test
    void malformedNumberIsWrappedWithRecordNumberAndCause() {
        CourseImporter importer = new CourseImporter();
        String data = "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                + "JAVA-102;Сломанная запись;BEGINNER;oops;5000.00";

        CourseImportException exception = assertThrows(
                CourseImportException.class,
                () -> importer.importFrom(new StringReader(data)));

        assertEquals(2, exception.getRecordNumber());
        assertEquals(CourseImportException.Code.MALFORMED_NUMBER, exception.getCode());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
        assertTrue(importer.publishedCourses().isEmpty());
    }

    @Test
    void validImportPublishesAllCourses() throws Exception {
        CourseImporter importer = new CourseImporter();
        String data = "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                + "JAVA-102;JDBC;INTERMEDIATE;60;15000.00";

        CourseImporter.ImportReport report = importer.importFrom(new StringReader(data));

        assertEquals(2, report.courses().size());
        assertEquals(2, importer.publishedCourses().size());
        assertEquals(2, importer.processedRecords());
    }
}
