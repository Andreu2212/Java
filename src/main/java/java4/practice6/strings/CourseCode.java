package java4.practice6.strings;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CourseCode {
    private static final Pattern PATTERN = Pattern.compile("([A-Z]{2,4})-(\\d{3})");

    private CourseCode() {
    }

    public static Parsed parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Код не может быть null");
        }
        String normalized = raw.strip().toUpperCase(Locale.ROOT);
        Matcher matcher = PATTERN.matcher(normalized);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Неверный формат кода: " + raw);
        }
        return new Parsed(matcher.group(1), Integer.parseInt(matcher.group(2)));
    }

    public record Parsed(String prefix, int number) {
        public String canonical() {
            return prefix + "-" + String.format(Locale.ROOT, "%03d", number);
        }
    }

    public static void run() {
        System.out.println("\n-- Регулярные выражения --");
        System.out.println("JAVA-101 -> " + parse(" java-101 "));
        System.out.println("Группы: " + parse("SQL-042").prefix() + ", " + parse("SQL-042").number());

        List<String> candidates = List.of("JAVA-101", "java-101", "JAVA-10", "JAVA-1001", "J AVA-101", "ЖАВА-101");
        for (String candidate : candidates) {
            try {
                System.out.println(candidate + " -> " + parse(candidate).canonical());
            } catch (RuntimeException exception) {
                System.out.println(candidate + " -> отказ: " + exception.getMessage());
            }
        }
    }
}
