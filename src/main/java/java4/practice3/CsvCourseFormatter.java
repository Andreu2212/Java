package java4.practice3;

import java4.practice2.Course;
import java4.practice2.CourseFormatter;

import java.util.Objects;

public final class CsvCourseFormatter implements CourseFormatter {
    @Override
    public String format(Course course) {
        Objects.requireNonNull(course, "course");
        return course.code() + ";" + course.title() + ";" + course.level() + ";" + course.durationHours();
    }
}
