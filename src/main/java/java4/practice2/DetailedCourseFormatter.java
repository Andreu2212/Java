package java4.practice2;

import java.util.Objects;

public final class DetailedCourseFormatter implements CourseFormatter {
    @Override
    public String format(Course course) {
        Objects.requireNonNull(course, "course");
        return "Курс " + course.code()
                + ": " + course.title()
                + ", уровень " + course.level()
                + ", " + course.durationHours() + " ч"
                + ", цена " + course.price() + " ₽";
    }
}
