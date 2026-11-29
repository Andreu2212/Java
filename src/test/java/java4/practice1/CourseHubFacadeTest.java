package java4.practice1;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Задание 15. Полная граница ошибок CourseHub.
 */
class CourseHubFacadeTest {

    private static final String VALID_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                    + "JAVA-102;JDBC;INTERMEDIATE;60;15000.00";

    private static final String MALFORMED_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                    + "JAVA-102;Сломанная запись;BEGINNER;oops;5000.00";

    private static final String INVALID_CODE_DATA =
            "BAD;Курс;BEGINNER;10;100.00";

    @Test
    void acceptedEnrollmentReturnsOkCode() {
        CourseHubFacade.EnrollmentOutcome outcome =
                new CourseHubFacade().enroll(CourseStatus.OPEN, 5, true, false, "S-42");

        assertEquals(EnrollmentDecisionTable.Action.ACCEPTED, outcome.action());
        assertEquals(ErrorCode.OK, outcome.code());
    }

    @Test
    void closedCourseReturnsStableCode() {
        CourseHubFacade.EnrollmentOutcome outcome =
                new CourseHubFacade().enroll(CourseStatus.CLOSED, 5, true, false, "S-42");

        assertEquals(EnrollmentDecisionTable.Action.REJECTED, outcome.action());
        assertEquals(ErrorCode.COURSE_CLOSED, outcome.code());
    }

    @Test
    void unmetPrerequisiteReturnsStableCode() {
        CourseHubFacade.EnrollmentOutcome outcome =
                new CourseHubFacade().enroll(CourseStatus.OPEN, 5, false, false, "S-42");

        assertEquals(ErrorCode.PREREQUISITE_NOT_MET, outcome.code());
    }

    @Test
    void fullCourseIsWaitlisted() {
        CourseHubFacade.EnrollmentOutcome outcome =
                new CourseHubFacade().enroll(CourseStatus.OPEN, 0, true, false, "S-42");

        assertEquals(EnrollmentDecisionTable.Action.WAITLISTED, outcome.action());
        assertEquals(ErrorCode.COURSE_FULL, outcome.code());
    }

    @Test
    void duplicateApplicationReturnsStableCode() {
        CourseHubFacade.EnrollmentOutcome outcome =
                new CourseHubFacade().enroll(CourseStatus.OPEN, 5, true, true, "S-42");

        assertEquals(ErrorCode.DUPLICATE_APPLICATION, outcome.code());
    }

    @Test
    void blankStudentIdIsProgrammingError() {
        CourseHubFacade facade = new CourseHubFacade();

        assertThrows(IllegalArgumentException.class,
                () -> facade.enroll(CourseStatus.OPEN, 5, true, false, " "));
    }

    @Test
    void importPublishesCoursesOnlyAfterSuccessfulClose() {
        CourseHubFacade facade = new CourseHubFacade();

        CourseHubFacade.ImportOutcome outcome = facade.importCatalog(new StringReader(VALID_DATA));

        assertTrue(outcome.success());
        assertEquals(ErrorCode.OK, outcome.code());
        assertEquals(2, outcome.courses().size());
        assertEquals(2, facade.publishedCourses().size());
        assertNull(facade.lastCause());
    }

    @Test
    void malformedRecordMapsToImportMalformedRecord() {
        CourseHubFacade facade = new CourseHubFacade();
        FailingCloseReader reader = new FailingCloseReader(MALFORMED_DATA, true);

        CourseHubFacade.ImportOutcome outcome = facade.importCatalog(reader);

        assertEquals(false, outcome.success());
        assertEquals(ErrorCode.IMPORT_MALFORMED_RECORD, outcome.code());
        assertInstanceOf(CourseImportException.class, outcome.cause());
        assertSame(outcome.cause(), facade.lastCause());
        assertInstanceOf(NumberFormatException.class, outcome.cause().getCause());
        assertEquals(1, outcome.cause().getSuppressed().length);
        assertTrue(reader.isClosed());
        assertTrue(facade.publishedCourses().isEmpty());
    }

    @Test
    void invalidCodeMapsToValidationError() {
        CourseHubFacade facade = new CourseHubFacade();

        CourseHubFacade.ImportOutcome outcome = facade.importCatalog(new StringReader(INVALID_CODE_DATA));

        assertEquals(ErrorCode.VALIDATION_ERROR, outcome.code());
        assertInstanceOf(CourseImportException.class, outcome.cause());
        assertInstanceOf(IllegalArgumentException.class, outcome.cause().getCause());
    }

    @Test
    void closeFailureMapsToImportIoError() {
        CourseHubFacade facade = new CourseHubFacade();
        FailingCloseReader reader = new FailingCloseReader(VALID_DATA, true);

        CourseHubFacade.ImportOutcome outcome = facade.importCatalog(reader);

        assertEquals(ErrorCode.IMPORT_IO_ERROR, outcome.code());
        assertInstanceOf(IOException.class, outcome.cause());
        assertTrue(facade.publishedCourses().isEmpty());
    }

    @Test
    void programmingErrorFromReaderIsNotCaught() {
        CourseHubFacade facade = new CourseHubFacade();

        assertThrows(NullPointerException.class,
                () -> facade.importCatalog(new ExplodingReader()));
    }

    @Test
    void resourcesAreClosedOnFailure() {
        FailingCloseReader reader = new FailingCloseReader(MALFORMED_DATA, true);

        new CourseHubFacade().importCatalog(reader);

        assertTrue(reader.isClosed());
    }

    /**
     * Reader, имитирующий дефект программы (NullPointerException).
     */
    private static final class ExplodingReader extends Reader {

        @Override
        public int read(char[] buffer, int offset, int length) {
            throw new NullPointerException("programming error");
        }

        @Override
        public void close() {
            // Закрывать нечего.
        }
    }
}
