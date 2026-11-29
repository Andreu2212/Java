package java4.practice1;

import java.util.ArrayList;
import java.util.List;

/**
 * Задание 4. Порядок выполнения try / catch / finally.
 */
public final class TryCatchFinallyDemo {

    private static final List<String> ORDER = new ArrayList<>();

    private TryCatchFinallyDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 4. try-catch-finally");

        reset();
        DemoOutput.line("return из try: " + returnFromTry() + ", порядок=" + ORDER);

        reset();
        DemoOutput.line("return из catch: " + returnFromCatch() + ", порядок=" + ORDER);

        reset();
        DemoOutput.line("return из finally: " + returnFromFinallyHidesException()
                + ", порядок=" + ORDER + ", исходное исключение скрыто");

        reset();
        try {
            throwAndFinally();
        } catch (IllegalStateException e) {
            DemoOutput.line("throw из try: исключение " + e.getMessage()
                    + " дошло до вызывающего, порядок=" + ORDER);
        }

        DemoOutput.line("");
        DemoOutput.line("Правило: finally предназначен для освобождения ресурсов.");
        DemoOutput.line("return из finally не используется: он подавляет исходное исключение.");
    }

    private static void reset() {
        ORDER.clear();
    }

    private static String returnFromTry() {
        try {
            ORDER.add("try");
            return "результат try";
        } finally {
            ORDER.add("finally");
        }
    }

    private static String returnFromCatch() {
        try {
            ORDER.add("try");
            throw new IllegalStateException("boom");
        } catch (IllegalStateException e) {
            ORDER.add("catch");
            return "результат catch";
        } finally {
            ORDER.add("finally");
        }
    }

    @SuppressWarnings("finally")
    private static String returnFromFinallyHidesException() {
        try {
            ORDER.add("try");
            throw new IllegalStateException("исходное исключение");
        } finally {
            ORDER.add("finally");
            return "результат finally";
        }
    }

    private static void throwAndFinally() {
        try {
            ORDER.add("try");
            throw new IllegalStateException("проброс");
        } finally {
            ORDER.add("finally");
        }
    }
}
