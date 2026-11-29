package java4.practice1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Курс учебного центра CourseHub.
 *
 * <p>Инварианты: код, название и уровень не пустые; длительность находится
 * в диапазоне {@value #MIN_DURATION_HOURS}..{@value #MAX_DURATION_HOURS};
 * цена неотрицательна. Завершённые часы изменяются только методом
 * {@link #completeHours(int)}.</p>
 */
public final class Course {

    public static final int MIN_DURATION_HOURS = 1;
    public static final int MAX_DURATION_HOURS = 300;

    private final CourseCode code;
    private final String title;
    private final CourseLevel level;
    private final int durationHours;
    private final BigDecimal price;
    private int completedHours;

    public Course(CourseCode code,
                  String title,
                  CourseLevel level,
                  int durationHours,
                  BigDecimal price) {
        this.code = Objects.requireNonNull(code, "code");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        this.title = title.strip();
        this.level = Objects.requireNonNull(level, "level");
        if (durationHours < MIN_DURATION_HOURS || durationHours > MAX_DURATION_HOURS) {
            throw new IllegalArgumentException(
                    "durationHours must be between " + MIN_DURATION_HOURS
                            + " and " + MAX_DURATION_HOURS + ", but was " + durationHours);
        }
        this.durationHours = durationHours;
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("price must be non-negative");
        }
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public CourseCode code() {
        return code;
    }

    public String title() {
        return title;
    }

    public CourseLevel level() {
        return level;
    }

    public int durationHours() {
        return durationHours;
    }

    public BigDecimal price() {
        return price;
    }

    public int completedHours() {
        return completedHours;
    }

    public int remainingHours() {
        return durationHours - completedHours;
    }

    /**
     * Отмечает прохождение очередной порции часов.
     *
     * @throws IllegalArgumentException если часы неположительны или превышают остаток
     */
    public void completeHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("hours must be positive");
        }
        if (hours > remainingHours()) {
            throw new IllegalArgumentException(
                    "cannot complete " + hours + " hours, remaining: " + remainingHours());
        }
        completedHours += hours;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Course that)) {
            return false;
        }
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "Course{code=" + code
                + ", title='" + title + '\''
                + ", level=" + level
                + ", durationHours=" + durationHours
                + ", completedHours=" + completedHours
                + '}';
    }
}
