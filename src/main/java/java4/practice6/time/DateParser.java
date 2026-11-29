package java4.practice6.time;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public final class DateParser {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    public static LocalDate parse(String raw) {
        if (raw == null) {
            throw new InvalidDateFieldException("date", "null", "Дата не указана", null);
        }
        try {
            return LocalDate.parse(raw.strip(), FORMAT);
        } catch (DateTimeParseException exception) {
            String field = detectField(raw.strip());
            throw new InvalidDateFieldException(field, raw, "Неверное поле " + field + " в дате: " + raw, exception);
        }
    }

    private static String detectField(String raw) {
        if (!raw.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
            return "date";
        }
        String[] parts = raw.split("\\.");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        if (month < 1 || month > 12) {
            return "month";
        }
        if (year < 1) {
            return "year";
        }
        if (day < 1 || day > YearMonth.of(year, month).lengthOfMonth()) {
            return "day";
        }
        return "date";
    }

    public static void run() {
        System.out.println("\n-- Разбор даты --");
        List<String> values = List.of("29.02.2024", "31.02.2024", "15.11.2026", "15.11.2026 лишнее", "1.2.2026");
        for (String value : values) {
            try {
                System.out.println(value + " -> " + parse(value));
            } catch (InvalidDateFieldException exception) {
                System.out.println(value + " -> поле " + exception.field()
                        + ", значение " + exception.rawValue()
                        + ", причина " + exception.getCause().getClass().getSimpleName());
            }
        }
    }
}
