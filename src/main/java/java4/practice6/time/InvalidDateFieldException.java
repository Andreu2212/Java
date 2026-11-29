package java4.practice6.time;

public class InvalidDateFieldException extends RuntimeException {
    private final String field;
    private final String rawValue;

    public InvalidDateFieldException(String field, String rawValue, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
        this.rawValue = rawValue;
    }

    public String field() {
        return field;
    }

    public String rawValue() {
        return rawValue;
    }
}
