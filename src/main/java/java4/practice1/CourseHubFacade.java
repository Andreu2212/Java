package java4.practice1;

import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Objects;

/**
 * Публичная граница use case-ов CourseHub.
 *
 * <p>Здесь различаются четыре вида исходов:</p>
 * <ul>
 *   <li>ожидаемый бизнес-отказ — возвращается {@link EnrollmentOutcome} с кодом;</li>
 *   <li>ожидаемая ошибка данных при импорте — {@link ImportOutcome} с кодом;</li>
 *   <li>инфраструктурная ошибка ввода-вывода — {@link ImportOutcome} с кодом
 *       {@link ErrorCode#IMPORT_IO_ERROR} и сохранённым cause;</li>
 *   <li>programming error — не перехватывается и пробрасывается вызывающему.</li>
 * </ul>
 *
 * <p>Глобальный {@code catch (Exception)} здесь запрещён: он превратил бы
 * дефект программы в «обычную» ошибку с кодом и скрыл бы место поломки.</p>
 */
public final class CourseHubFacade {

    private final CourseImporter importer;
    private Throwable lastCause;

    public CourseHubFacade() {
        this(new CourseImporter());
    }

    public CourseHubFacade(CourseImporter importer) {
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    /**
     * Выполняет зачисление, возвращая ожидаемый результат вместо исключения.
     *
     * @throws IllegalArgumentException при нарушении контракта вызова
     *                                  (programming error)
     */
    public EnrollmentOutcome enroll(CourseStatus status,
                                    int freeSeats,
                                    boolean prerequisiteMet,
                                    boolean alreadyApplied,
                                    String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be blank");
        }
        EnrollmentDecisionTable.Decision decision =
                EnrollmentDecisionTable.decide(status, freeSeats, prerequisiteMet, alreadyApplied);
        return new EnrollmentOutcome(decision.action(), decision.code(), decision.message());
    }

    /**
     * Импортирует каталог. Ловятся только конкретные ожидаемые исключения.
     * {@link RuntimeException} и {@link Error} проходят наружу без изменений.
     */
    public ImportOutcome importCatalog(Reader reader) {
        Objects.requireNonNull(reader, "reader");
        try {
            CourseImporter.ImportReport report = importer.importFrom(reader);
            this.lastCause = null;
            return ImportOutcome.success(report.courses());
        } catch (CourseImportException e) {
            this.lastCause = e;
            ErrorCode code = e.getCode() == CourseImportException.Code.MALFORMED_NUMBER
                    ? ErrorCode.IMPORT_MALFORMED_RECORD
                    : ErrorCode.VALIDATION_ERROR;
            return ImportOutcome.failure(code, e);
        } catch (IOException e) {
            this.lastCause = e;
            return ImportOutcome.failure(ErrorCode.IMPORT_IO_ERROR, e);
        }
    }

    public Throwable lastCause() {
        return lastCause;
    }

    public List<Course> publishedCourses() {
        return importer.publishedCourses();
    }

    public record EnrollmentOutcome(EnrollmentDecisionTable.Action action,
                                    ErrorCode code,
                                    String message) {
    }

    public record ImportOutcome(boolean success,
                                List<Course> courses,
                                ErrorCode code,
                                Throwable cause) {

        public ImportOutcome {
            courses = List.copyOf(courses);
        }

        static ImportOutcome success(List<Course> courses) {
            return new ImportOutcome(true, courses, ErrorCode.OK, null);
        }

        static ImportOutcome failure(ErrorCode code, Throwable cause) {
            return new ImportOutcome(false, List.of(), code, cause);
        }
    }
}
