package java4.practice6.strings;

public final class ReportBuilder {
    private ReportBuilder() {
    }

    public static void run() {
        System.out.println("\n-- StringBuilder --");
        int lines = 10000;
        long concatStart = System.nanoTime();
        String concatenated = buildWithConcat(lines);
        long concatNanos = System.nanoTime() - concatStart;
        long builderStart = System.nanoTime();
        String built = buildWithBuilder(lines);
        long builderNanos = System.nanoTime() - builderStart;

        System.out.println("Длина concat: " + concatenated.length() + ", StringBuilder: " + built.length());
        System.out.println("Содержимое совпадает: " + concatenated.equals(built));
        System.out.println("concat: " + concatNanos + " нс, StringBuilder: " + builderNanos + " нс");
        System.out.println("concat в цикле создаёт новую строку на каждой итерации, StringBuilder изменяет буфер.");
    }

    static String buildWithConcat(int lines) {
        String result = "";
        for (int i = 0; i < lines; i++) {
            result += "Строка " + i + "\n";
        }
        return result;
    }

    static String buildWithBuilder(int lines) {
        StringBuilder builder = new StringBuilder(lines * 16);
        for (int i = 0; i < lines; i++) {
            builder.append("Строка ").append(i).append('\n');
        }
        return builder.toString();
    }
}
