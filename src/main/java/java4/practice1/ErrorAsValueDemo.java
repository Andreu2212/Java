package java4.practice1;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Задание 7. Ошибка как значение или исключение: контрастные контракты для
 * findCourse, parseCourse, enroll и calculatePrice.
 */
public final class ErrorAsValueDemo {

    private ErrorAsValueDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 7. Ошибка как значение или исключение");

        Course course = new Course(
                CourseCode.of("JAVA-101"),
                "Основы Java",
                CourseLevel.BEGINNER,
                40,
                new BigDecimal("10000.00"));
        CourseCatalog catalog = new CourseCatalog();
        catalog.add(course);

        Optional<Course> found = catalog.findCourse(course.code());
        DemoOutput.line("findCourse(JAVA-101): " + found.map(Course::title).orElse("не найден"));

        Optional<Course> missing = catalog.findCourse(CourseCode.of("JAVA-999"));
        DemoOutput.line("findCourse(JAVA-999) isPresent: " + missing.isPresent()
                + " (отсутствие — нормальный результат)");

        Result<Course> parseFailure = catalog.parseCourse("JAVA-102;Bad;BEGINNER;oops;100.00");
        DemoOutput.line("parseCourse(плохая строка): isOk=" + parseFailure.isOk()
                + ", code=" + ((Result.Err<Course>) parseFailure).code()
                + ", cause=" + ((Result.Err<Course>) parseFailure).cause().getClass().getSimpleName());

        Result<Course> parseSuccess = catalog.parseCourse("JAVA-103;JDBC;INTERMEDIATE;60;15000.00");
        DemoOutput.line("parseCourse(валидная строка): isOk=" + parseSuccess.isOk());

        EnrollmentService service = new EnrollmentService(1);
        try {
            service.enroll(course, "S-1", true);
            service.enroll(course, "S-2", true);
        } catch (EnrollmentRejectedException e) {
            DemoOutput.line("enroll: ожидаемый checked-отказ " + e.getReasonCode());
        }

        try {
            catalog.calculatePrice(course, new BigDecimal("120"));
        } catch (IllegalArgumentException e) {
            DemoOutput.line("calculatePrice(120%): programming error — " + e.getMessage());
        }
        DemoOutput.line("calculatePrice(10%): " + catalog.calculatePrice(course, new BigDecimal("10"))
                + " RUB");
    }
}
