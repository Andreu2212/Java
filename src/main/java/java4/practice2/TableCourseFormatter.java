package java4.practice2;

import java.util.Objects;

public final class TableCourseFormatter implements CourseFormatter {
    @Override
    public String format(Course course) {
        Objects.requireNonNull(course, "course");
        return "| " + course.code()
                + " | " + course.title()
                + " | " + course.durationHours()
                + " | " + course.price() + " |";
    }
}
