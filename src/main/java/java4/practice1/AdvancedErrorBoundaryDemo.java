package java4.practice1;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

/**
 * Задания 13–15. Таблица решений, ресурс с двумя отказами и полная граница
 * ошибок CourseHub.
 */
public final class AdvancedErrorBoundaryDemo {

    private static final String VALID_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                    + "JAVA-102;JDBC;INTERMEDIATE;60;15000.00";

    private static final String MALFORMED_DATA =
            "JAVA-101;Основы Java;BEGINNER;40;10000.00\n"
                    + "JAVA-102;Сломанная запись;BEGINNER;oops;5000.00";

    private AdvancedErrorBoundaryDemo() {
    }

    static void run() {
        decisionTable();
        twoFailures();
        fullErrorBoundary();
    }

    private static void decisionTable() {
        DemoOutput.section("Задание 13. Таблица решений и зачисление");

        record Case(CourseStatus status, int seats, boolean prerequisite, boolean applied) {
        }

        List<Case> cases = List.of(
                new Case(CourseStatus.OPEN, 5, true, false),
                new Case(CourseStatus.CLOSED, 5, true, false),
                new Case(CourseStatus.OPEN, 5, false, false),
                new Case(CourseStatus.OPEN, 0, true, false),
                new Case(CourseStatus.OPEN, 5, true, true),
                new Case(CourseStatus.CLOSED, 0, false, true),
                new Case(CourseStatus.OPEN, 0, false, false));

        System.out.printf("%-7s %-6s %-12s %-9s -> %-11s %s%n",
                "Статус", "Места", "Prerequisite", "Повторно", "Решение", "Код");
        for (Case c : cases) {
            EnrollmentDecisionTable.Decision decision =
                    EnrollmentDecisionTable.decide(c.status(), c.seats(), c.prerequisite(), c.applied());
            System.out.printf("%-7s %-6d %-12s %-9s -> %-11s %s%n",
                    c.status(), c.seats(), c.prerequisite(), c.applied(),
                    decision.action(), decision.code());
        }
        DemoOutput.line("Комбинации, перекрытые более ранним правилом, не дублируются.");
    }

    private static void twoFailures() {
        DemoOutput.section("Задание 14. Ресурс с двумя отказами");

        CourseImporter importer = new CourseImporter();
        FailingCloseReader reader = new FailingCloseReader(MALFORMED_DATA, true);
        try {
            importer.importFrom(reader);
        } catch (CourseImportException e) {
            DemoOutput.line("Основное исключение: " + e.getClass().getSimpleName()
                    + ", запись #" + e.getRecordNumber());
            DemoOutput.line("Cause: " + e.getCause().getClass().getSimpleName());
            DemoOutput.line("Suppressed: " + e.getSuppressed().length);
            for (Throwable suppressed : e.getSuppressed()) {
                DemoOutput.line("  " + suppressed.getClass().getSimpleName()
                        + ": " + suppressed.getMessage());
            }
        } catch (IOException e) {
            DemoOutput.line("Ошибка ввода-вывода: " + e.getMessage());
        }
        DemoOutput.line("Обработано до отказа: " + importer.processedRecords());
        DemoOutput.line("Опубликовано: " + importer.publishedCourses().size()
                + " (частичная публикация запрещена)");
        DemoOutput.line("Reader закрыт: " + reader.isClosed());

        CourseImporter closeOnly = new CourseImporter();
        FailingCloseReader closeReader = new FailingCloseReader(VALID_DATA, true);
        try {
            closeOnly.importFrom(closeReader);
        } catch (CourseImportException e) {
            DemoOutput.line("Неожиданная доменная ошибка: " + e.getMessage());
        } catch (IOException e) {
            DemoOutput.line("Только ошибка close: " + e.getMessage());
        }
        DemoOutput.line("Опубликовано после ошибки close: "
                + closeOnly.publishedCourses().size());
    }

    private static void fullErrorBoundary() {
        DemoOutput.section("Задание 15. Полная граница ошибок CourseHub");

        CourseHubFacade facade = new CourseHubFacade();

        CourseHubFacade.ImportOutcome success = facade.importCatalog(new StringReader(VALID_DATA));
        DemoOutput.line("Импорт успешен: " + success.success()
                + ", курсов: " + success.courses().size()
                + ", code: " + success.code());

        CourseHubFacade.ImportOutcome malformed =
                new CourseHubFacade().importCatalog(new FailingCloseReader(MALFORMED_DATA, true));
        DemoOutput.line("Malformed record: success=" + malformed.success()
                + ", code=" + malformed.code()
                + ", cause=" + malformed.cause().getClass().getSimpleName()
                + ", suppressed=" + malformed.cause().getSuppressed().length);

        CourseHubFacade.ImportOutcome io =
                new CourseHubFacade().importCatalog(new FailingCloseReader(VALID_DATA, true));
        DemoOutput.line("Infrastructure error: code=" + io.code()
                + ", cause=" + io.cause().getClass().getSimpleName());

        CourseHubFacade.ImportOutcome validation =
                new CourseHubFacade().importCatalog(new StringReader("BAD;Курс;BEGINNER;10;100.00"));
        DemoOutput.line("Domain validation: code=" + validation.code()
                + ", cause=" + validation.cause().getCause().getClass().getSimpleName());

        printEnrollment(facade, "Принято", CourseStatus.OPEN, 5, true, false);
        printEnrollment(facade, "Курс закрыт", CourseStatus.CLOSED, 5, true, false);
        printEnrollment(facade, "Нет prerequisite", CourseStatus.OPEN, 5, false, false);
        printEnrollment(facade, "Нет мест", CourseStatus.OPEN, 0, true, false);
        printEnrollment(facade, "Повторная заявка", CourseStatus.OPEN, 5, true, true);

        try {
            facade.enroll(CourseStatus.OPEN, 5, true, false, " ");
        } catch (IllegalArgumentException e) {
            DemoOutput.line("Programming error (studentId): " + e.getMessage()
                    + " — не превращается в error code");
        }

        try {
            facade.importCatalog(new ExplodingReader());
        } catch (NullPointerException e) {
            DemoOutput.line("Programming error из Reader проброшена наружу: "
                    + e.getMessage() + " — глобальный catch (Exception) не используется");
        }
    }

    private static void printEnrollment(CourseHubFacade facade,
                                        String label,
                                        CourseStatus status,
                                        int seats,
                                        boolean prerequisite,
                                        boolean applied) {
        CourseHubFacade.EnrollmentOutcome outcome =
                facade.enroll(status, seats, prerequisite, applied, "S-42");
        DemoOutput.line(label + ": " + outcome.action() + " / " + outcome.code());
    }

    /**
     * Reader, имитирующий дефект программы: facade не должен его перехватывать.
     */
    private static final class ExplodingReader extends Reader {

        @Override
        public int read(char[] buffer, int offset, int length) {
            throw new NullPointerException("programming error in reader");
        }

        @Override
        public void close() {
            // Закрывать нечего.
        }
    }
}
