package java4.practice1;

import java.util.Objects;

/**
 * Типизированный результат операции, для которой ошибка является ожидаемым
 * исходом, а не аварией.
 *
 * @param <T> тип успешного значения
 */
public sealed interface Result<T> permits Result.Ok, Result.Err {

    boolean isOk();

    record Ok<T>(T value) implements Result<T> {

        public Ok {
            Objects.requireNonNull(value, "value");
        }

        @Override
        public boolean isOk() {
            return true;
        }
    }

    record Err<T>(String code, String message, Throwable cause) implements Result<T> {

        public Err {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(message, "message");
        }

        @Override
        public boolean isOk() {
            return false;
        }
    }

    static <T> Result<T> ok(T value) {
        return new Ok<>(value);
    }

    static <T> Result<T> err(String code, String message, Throwable cause) {
        return new Err<>(code, message, cause);
    }
}
