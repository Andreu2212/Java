package java4.practice2;

import java.math.BigDecimal;
import java.util.List;

public final class FormattersDemo {
    private FormattersDemo() {
    }

    public static void run() {
        Course course = new Course(
                "java-101",
                "  Основы Java  ",
                Course.Level.BEGINNER,
                40,
                new BigDecimal("14990")
        );

        List<CourseFormatter> formatters = List.of(
                new CompactCourseFormatter(),
                new DetailedCourseFormatter(),
                new TableCourseFormatter()
        );

        for (CourseFormatter formatter : formatters) {
            System.out.println(formatter.getClass().getSimpleName() + ": " + formatter.format(course));
        }
    }
}
