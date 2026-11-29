package java4.practice1;

/**
 * Задание 1. Чтение stack trace на цепочке из четырёх методов.
 */
public final class StackTraceDemo {

    private StackTraceDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 1. Прочитать stack trace");

        DemoOutput.line("Ошибочный запуск: мест нет, но проверка выполняется слишком поздно.");
        try {
            enrollStudent(0);
        } catch (IllegalStateException e) {
            printDiagnostics(e);
        }

        DemoOutput.line("");
        DemoOutput.line("Исправление причины: проверяем вместимость до входа в цепочку.");
        try {
            if (isSeatAvailable(5)) {
                enrollStudent(5);
                DemoOutput.line("Зачисление выполнено: места есть.");
            }
        } catch (IllegalStateException e) {
            DemoOutput.line("Неожиданная ошибка: " + e.getMessage());
        }
    }

    private static boolean isSeatAvailable(int availableSeats) {
        if (availableSeats <= 0) {
            DemoOutput.line("Отказ без исключения: свободных мест нет.");
            return false;
        }
        return true;
    }

    private static void enrollStudent(int availableSeats) {
        verifyCourse(availableSeats);
    }

    private static void verifyCourse(int availableSeats) {
        reserveSeat(availableSeats);
    }

    private static void reserveSeat(int availableSeats) {
        requireSeats(availableSeats);
    }

    private static void requireSeats(int availableSeats) {
        if (availableSeats <= 0) {
            throw new IllegalStateException("No seats available for JAVA-101");
        }
    }

    private static void printDiagnostics(IllegalStateException e) {
        DemoOutput.line("Тип: " + e.getClass().getName());
        DemoOutput.line("Сообщение: " + e.getMessage());
        StackTraceElement[] frames = e.getStackTrace();
        DemoOutput.line("Место возникновения: " + frames[0]);
        DemoOutput.line("Путь вызовов (от точки возникновения к main):");
        for (StackTraceElement frame : frames) {
            if (frame.getClassName().startsWith("java4.practice1")) {
                DemoOutput.line("  at " + frame);
            }
        }
    }
}
