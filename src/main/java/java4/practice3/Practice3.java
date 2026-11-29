package java4.practice3;

import java4.practice2.CompactCourseFormatter;
import java4.practice2.Course;
import java4.practice2.CourseFormatter;
import java4.practice2.DetailedCourseFormatter;
import java4.practice2.EmailSender;
import java4.practice2.NotificationSender;
import java4.practice2.TableCourseFormatter;

import java.math.BigDecimal;
import java.util.List;

public final class Practice3 {
    private Practice3() {
    }

    public static void run() {
        System.out.println("\n=== Практика 3. Интерфейсы и полиморфизм: расширения ===");
        System.out.println("Темы практики 3 совпадают с практикой 2, общее ядро находится в java4.practice2.");

        Course course = new Course("JAVA-501", "Функциональная Java", Course.Level.ADVANCED, 36, new BigDecimal("17900"));
        List<CourseFormatter> formatters = List.of(
                new CompactCourseFormatter(),
                new DetailedCourseFormatter(),
                new TableCourseFormatter(),
                new CsvCourseFormatter()
        );
        for (CourseFormatter formatter : formatters) {
            System.out.println(formatter.getClass().getSimpleName() + ": " + formatter.format(course));
        }

        NotificationSender limited = new RateLimitedSender(new EmailSender(), 2);
        System.out.println(limited.send("student@example.com", "Первое"));
        System.out.println(limited.send("student@example.com", "Второе"));
        try {
            limited.send("student@example.com", "Третье");
        } catch (RuntimeException exception) {
            System.out.println("Ограничение: " + exception.getMessage());
        }

        AccessDecision[] decisions = {
                new AccessDecision.Granted("s-1", "JAVA-501"),
                new AccessDecision.Denied("s-2", "NO_PAYMENT"),
                new AccessDecision.Pending("s-3", "CHECK_PREREQUISITES"),
                new AccessDecision.Expired("s-4")
        };
        for (AccessDecision decision : decisions) {
            System.out.println(describe(decision));
        }
    }

    static String describe(AccessDecision decision) {
        return switch (decision) {
            case AccessDecision.Granted granted ->
                    "Доступ выдан " + granted.studentId() + " к " + granted.courseCode();
            case AccessDecision.Denied denied ->
                    "Доступ запрещён " + denied.studentId() + ": " + denied.reason();
            case AccessDecision.Pending pending ->
                    "Ожидает решения " + pending.studentId() + ": " + pending.reason();
            case AccessDecision.Expired expired ->
                    "Доступ истёк у " + expired.studentId();
        };
    }
}
