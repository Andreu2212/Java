package java4.practice1;

/**
 * Небольшой помощник для единообразного вывода демонстраций в консоль.
 */
final class DemoOutput {

    private DemoOutput() {
    }

    static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    static void subsection(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    static void line(String text) {
        System.out.println(text);
    }
}
