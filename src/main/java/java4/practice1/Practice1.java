package java4.practice1;

/**
 * Точка входа практики 1: последовательно запускает демонстрации всех заданий.
 */
public final class Practice1 {

    private Practice1() {
    }

    public static void run() {
        System.out.println("############################################################");
        System.out.println("# Практика 1. Ошибки, исключения и первые тесты");
        System.out.println("############################################################");

        StackTraceDemo.run();
        ExceptionClassification.run();
        EnrollmentRejectedDemo.run();
        TryCatchFinallyDemo.run();
        TryWithResourcesDemo.run();
        CourseImportDemo.run();
        ErrorAsValueDemo.run();
        AdvancedErrorBoundaryDemo.run();

        System.out.println();
        System.out.println("JUnit-тесты практики 1: src/test/java/java4/practice1/");
    }
}
