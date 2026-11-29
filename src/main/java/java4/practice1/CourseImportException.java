package java4.practice1;

import java.util.Objects;

/**
 * Ошибка импорта каталога курсов.
 *
 * <p>Содержит номер записи и исходную причину. На уровне импорта ловятся только
 * конкретные ожидаемые исключения parser-а, а не {@link Exception}.</p>
 */
public class CourseImportException extends Exception {

    /**
     * Категория ошибки записи.
     */
    public enum Code {
        MALFORMED_NUMBER,
        VALIDATION_ERROR
    }

    private final int recordNumber;
    private final Code code;

    public CourseImportException(int recordNumber, Code code, Throwable cause) {
        super("Import failed at record #" + recordNumber + ": " + cause.getMessage(), cause);
        if (recordNumber < 1) {
            throw new IllegalArgumentException("recordNumber must be positive");
        }
        this.recordNumber = recordNumber;
        this.code = Objects.requireNonNull(code, "code");
    }

    public int getRecordNumber() {
        return recordNumber;
    }

    public Code getCode() {
        return code;
    }
}
