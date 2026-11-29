package java4.practice1;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Низкоуровневый parser строки курса.
 *
 * <p>Формат: {@code CODE;TITLE;LEVEL;DURATION_HOURS;PRICE}. Parser намеренно
 * не знает о границе импорта и пробрасывает {@link NumberFormatException} при
 * некорректном числе. Преобразование в доменную ошибку выполняет
 * {@link CourseImporter}.</p>
 */
public final class CourseParser {

    public Course parseLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("line must not be null");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("record must contain exactly 5 fields");
        }

        CourseCode code = CourseCode.of(parts[0]);
        String title = parts[1].strip();
        CourseLevel level = CourseLevel.valueOf(parts[2].strip().toUpperCase(Locale.ROOT));
        int durationHours = Integer.parseInt(parts[3].strip());
        BigDecimal price = new BigDecimal(parts[4].strip());
        return new Course(code, title, level, durationHours, price);
    }
}
