package java4.practice1;

/**
 * Задание 5. Try-with-resources, закрытие при успехе и исключении,
 * подавленные исключения.
 */
public final class TryWithResourcesDemo {

    private TryWithResourcesDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 5. Try-with-resources и suppressed exceptions");

        LoggingResource success = new LoggingResource("success", false, false);
        try (LoggingResource resource = success) {
            resource.use();
        }
        DemoOutput.line("Успешный сценарий: " + success.events());

        LoggingResource useFailure = new LoggingResource("use-failure", true, false);
        try (LoggingResource resource = useFailure) {
            resource.use();
        } catch (IllegalStateException e) {
            DemoOutput.line("Ошибка в use: " + e.getMessage());
        }
        DemoOutput.line("Ресурс закрыт после ошибки: " + useFailure.events());

        LoggingResource closeFailure = new LoggingResource("close-failure", false, true);
        try (LoggingResource resource = closeFailure) {
            resource.use();
        } catch (IllegalStateException e) {
            DemoOutput.line("Ошибка в close: " + e.getMessage());
        }
        DemoOutput.line("События: " + closeFailure.events());

        DemoOutput.line("");
        DemoOutput.line("Ошибка и в use, и в close:");
        LoggingResource bothFailure = new LoggingResource("both-failure", true, true);
        try (LoggingResource resource = bothFailure) {
            resource.use();
        } catch (IllegalStateException e) {
            DemoOutput.line("Основное исключение: " + e.getMessage());
            DemoOutput.line("Количество suppressed: " + e.getSuppressed().length);
            for (Throwable suppressed : e.getSuppressed()) {
                DemoOutput.line("  suppressed: " + suppressed.getMessage());
            }
        }
        DemoOutput.line("События: " + bothFailure.events());
    }
}
