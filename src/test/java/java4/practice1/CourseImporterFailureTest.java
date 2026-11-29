package java4.practice1;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Задание 14. Основное и suppressed исключение, число обработанных записей,
 * отсутствие частичной публикации.
 */
class CourseImporterFailureTest {

    private static final String MALFORMED_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                    + "JAVA-102;Сломанная запись;BEGINNER;oops;5000.00";

    private static final String VALID_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00";

    @Test
    void malformedRecordAndCloseFailureProducesSuppressedException() {
        CourseImporter importer = new CourseImporter();
        FailingCloseReader reader = new FailingCloseReader(MALFORMED_DATA, true);

        CourseImportException exception = assertThrows(
                CourseImportException.class,
                () -> importer.importFrom(reader));

        assertEquals(2, exception.getRecordNumber());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
        assertEquals(1, exception.getSuppressed().length);
        assertInstanceOf(IOException.class, exception.getSuppressed()[0]);
        assertEquals(1, importer.processedRecords());
        assertTrue(importer.publishedCourses().isEmpty());
        assertTrue(reader.isClosed());
    }

    @Test
    void closeFailureAfterSuccessfulReadDoesNotPublish() {
        CourseImporter importer = new CourseImporter();
        FailingCloseReader reader = new FailingCloseReader(VALID_DATA, true);

        IOException exception = assertThrows(IOException.class, () -> importer.importFrom(reader));

        assertEquals("close failed", exception.getMessage());
        assertTrue(importer.publishedCourses().isEmpty());
        assertTrue(reader.isClosed());
    }
}
