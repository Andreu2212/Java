package java4.practice1;

import java.math.BigDecimal;

import static java4.practice1.EnrollmentRejectedException.ReasonCode.COURSE_FULL;

/**
 * Задание 3. Собственное checked-исключение и сохранение причины.
 */
public final class EnrollmentRejectedDemo {

    private EnrollmentRejectedDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 3. Собственное исключение EnrollmentRejectedException");

        try {
            EnrollmentService service = new EnrollmentService(1);
            Course course = new Course(
                    CourseCode.of("JAVA-101"),
                    "Основы Java",
                    CourseLevel.BEGINNER,
                    40,
                    new BigDecimal("10000.00"));
            service.enroll(course, "S-1", true);
            service.enroll(course, "S-2", true);
        } catch (EnrollmentRejectedException e) {
            DemoOutput.line("Тип: " + e.getClass().getSimpleName());
            DemoOutput.line("Сообщение: " + e.getMessage());
            DemoOutput.line("toString: " + e);
            DemoOutput.line("studentId (поле): " + e.getStudentId());
            DemoOutput.line("courseId (поле): " + e.getCourseId());
            DemoOutput.line("reasonCode: " + e.getReasonCode());
            DemoOutput.line("studentId отсутствует в сообщении: "
                    + !e.getMessage().contains(e.getStudentId()));
        }

        DemoOutput.line("");
        DemoOutput.line("Оборачивание исходной причины:");
        EnrollmentRejectedException wrapped = new EnrollmentRejectedException(
                "S-3",
                "JAVA-101",
                COURSE_FULL,
                new IllegalStateException("capacity=0"));
        DemoOutput.line("cause: " + wrapped.getCause().getClass().getSimpleName()
                + " (" + wrapped.getCause().getMessage() + ")");
        DemoOutput.line("cause сохранён: " + (wrapped.getCause() != null));
    }
}
