package java4.practice4;

import java4.practice1.Course;
import java4.practice1.CourseCode;
import java4.practice1.CourseLevel;
import java4.practice1.EnrollmentRejectedException;
import java4.practice1.EnrollmentService;
import java4.practice1.ExceptionClassification;

import java.math.BigDecimal;

public final class Practice4 {
    private Practice4() {
    }

    public static void run() {
        System.out.println("\n=== Практика 4. Исключения и тестирование ===");
        System.out.println("Темы практики 4 совпадают с практикой 1; ниже дополнительные сценарии.");

        try {
            new CourseCodeReader().read(0);
        } catch (IllegalStateException exception) {
            StackTraceElement first = exception.getStackTrace()[0];
            System.out.println("Первый кадр: " + first.getClassName() + "." + first.getMethodName());
            System.out.println("Сообщение: " + exception.getMessage());
        }

        ExceptionClassification.situations().stream()
                .limit(3)
                .forEach(situation -> System.out.println(situation.policy() + ": " + situation.name()));

        try {
            new FailingResource().use();
        } catch (RuntimeException exception) {
            System.out.println("Основное исключение: " + exception.getMessage());
            for (Throwable suppressed : exception.getSuppressed()) {
                System.out.println("Подавленное: " + suppressed.getMessage());
            }
        }

        Course course = new Course(
                CourseCode.of("JAVA-404"),
                "Надёжность",
                CourseLevel.INTERMEDIATE,
                20,
                new BigDecimal("7900")
        );
        EnrollmentService service = new EnrollmentService(1);
        try {
            service.enroll(course, "s-1", true);
            service.enroll(course, "s-2", true);
        } catch (EnrollmentRejectedException exception) {
            System.out.println("Отказ: " + exception.getReasonCode() + ", записано " + service.enrolledCount(course.code()));
        }

        System.out.println("Дополнительные JUnit-тесты: src/test/java/java4/practice4/");
    }

    static final class CourseCodeReader {
        void read(int attempts) {
            if (attempts == 0) {
                throw new IllegalStateException("Нет попыток чтения");
            }
        }
    }

    static final class FailingResource implements AutoCloseable {
        void use() {
            try (FailingResource resource = this) {
                throw new IllegalStateException("Ошибка в теле try");
            }
        }

        @Override
        public void close() {
            throw new IllegalStateException("Ошибка при закрытии");
        }
    }
}
