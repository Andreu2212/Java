package java4.practice1;

import java.io.IOException;
import java.io.StringReader;

/**
 * Задание 6. Граница перевода исключения: NumberFormatException
 * преобразуется в CourseImportException с номером записи и cause.
 */
public final class CourseImportDemo {

    private CourseImportDemo() {
    }

    static void run() {
        DemoOutput.section("Задание 6. Граница перевода исключения");

        CourseImporter importer = new CourseImporter();
        String data = String.join("\n",
                "JAVA-101;Основы Java;BEGINNER;40;10000.00",
                "JAVA-102;Сломанная запись;BEGINNER;oops;5000.00");

        try (StringReader reader = new StringReader(data)) {
            importer.importFrom(reader);
        } catch (CourseImportException e) {
            DemoOutput.line("Поймано: " + e.getClass().getSimpleName());
            DemoOutput.line("Номер записи: " + e.getRecordNumber());
            DemoOutput.line("Код: " + e.getCode());
            DemoOutput.line("cause: " + e.getCause().getClass().getSimpleName()
                    + " (" + e.getCause().getMessage() + ")");
            DemoOutput.line("Сообщение: " + e.getMessage());
        } catch (IOException e) {
            DemoOutput.line("Ошибка ввода-вывода: " + e.getMessage());
        }

        DemoOutput.line("Опубликовано записей после отказа: "
                + importer.publishedCourses().size() + " (all-or-nothing)");
    }
}
