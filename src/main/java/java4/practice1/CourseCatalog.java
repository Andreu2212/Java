package java4.practice1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Каталог курсов, демонстрирующий разные контракты ошибок.
 *
 * <ul>
 *   <li>{@link #findCourse(CourseCode)} — отсутствие курса нормально, поэтому {@link Optional};</li>
 *   <li>{@link #parseCourse(String)} — некорректная строка ожидаема, поэтому {@link Result};</li>
 *   <li>{@link #calculatePrice(Course, BigDecimal)} — неверный процент является
 *       programming error, поэтому unchecked {@link IllegalArgumentException}.</li>
 * </ul>
 */
public final class CourseCatalog {

    private final Map<CourseCode, Course> courses = new LinkedHashMap<>();
    private final CourseParser parser = new CourseParser();

    public void add(Course course) {
        Objects.requireNonNull(course, "course");
        courses.put(course.code(), course);
    }

    public Optional<Course> findCourse(CourseCode code) {
        return Optional.ofNullable(courses.get(code));
    }

    public Result<Course> parseCourse(String line) {
        try {
            return Result.ok(parser.parseLine(line));
        } catch (NumberFormatException e) {
            return Result.err("PARSE_ERROR", "Некорректное число в строке курса", e);
        } catch (IllegalArgumentException e) {
            return Result.err("VALIDATION_ERROR", e.getMessage(), e);
        }
    }

    /**
     * Считает цену со скидкой и округляет до копеек.
     *
     * @throws IllegalArgumentException если процент не входит в диапазон 0..100
     */
    public BigDecimal calculatePrice(Course course, BigDecimal discountPercent) {
        Objects.requireNonNull(course, "course");
        if (discountPercent == null) {
            throw new IllegalArgumentException("discountPercent must not be null");
        }
        if (discountPercent.signum() < 0
                || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("discountPercent must be between 0 and 100");
        }
        BigDecimal multiplier = BigDecimal.valueOf(100)
                .subtract(discountPercent)
                .divide(BigDecimal.valueOf(100));
        return course.price().multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
