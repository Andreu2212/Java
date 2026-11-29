package java4.practice1;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Код курса в нормализованном виде.
 *
 * <p>Допустимый формат: 2–4 заглавные латинские буквы, дефис и три цифры,
 * например {@code JAVA-101}. Нормализация выполняет strip и перевод в верхний
 * регистр с фиксированной локалью {@link Locale#ROOT}, чтобы результат не
 * зависел от национальных настроек компьютера.</p>
 */
public final class CourseCode {

    private static final Pattern FORMAT = Pattern.compile("[A-Z]{2,4}-\\d{3}");

    private final String value;

    private CourseCode(String value) {
        this.value = value;
    }

    public static CourseCode of(String raw) {
        return new CourseCode(normalize(raw));
    }

    /**
     * Нормализует код и проверяет его формат целиком, а не частичным совпадением.
     *
     * @throws IllegalArgumentException если код равен {@code null} или не соответствует формату
     */
    public static String normalize(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("course code must not be null");
        }
        String normalized = raw.strip().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(normalized).matches()) {
            throw new IllegalArgumentException("invalid course code: " + raw);
        }
        return normalized;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CourseCode that)) {
            return false;
        }
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
