package java4.practice1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Импортёр каталога курсов с контрактом all-or-nothing.
 *
 * <p>Записи сначала собираются в локальный список. Публикация выполняется
 * только после успешного завершения блока try-with-resources, то есть после
 * закрытия ресурса. Если чтение или закрытие завершилось ошибкой, частично
 * прочитанный каталог наружу не попадает.</p>
 */
public final class CourseImporter {

    private final CourseParser parser = new CourseParser();
    private List<Course> published = List.of();
    private int processedRecords;

    /**
     * @throws CourseImportException при ошибке формата или валидации записи
     * @throws IOException            при ошибке ввода-вывода, включая ошибку закрытия
     */
    public ImportReport importFrom(Reader reader) throws CourseImportException, IOException {
        Objects.requireNonNull(reader, "reader");
        List<Course> parsed = new ArrayList<>();
        int lineNumber = 0;

        try (BufferedReader buffered = new BufferedReader(reader)) {
            String line;
            while ((line = buffered.readLine()) != null) {
                lineNumber++;
                try {
                    parsed.add(parser.parseLine(line));
                } catch (NumberFormatException e) {
                    this.processedRecords = parsed.size();
                    throw new CourseImportException(lineNumber, CourseImportException.Code.MALFORMED_NUMBER, e);
                } catch (IllegalArgumentException e) {
                    this.processedRecords = parsed.size();
                    throw new CourseImportException(lineNumber, CourseImportException.Code.VALIDATION_ERROR, e);
                }
            }
        }

        List<Course> snapshot = List.copyOf(parsed);
        this.published = snapshot;
        this.processedRecords = lineNumber;
        return new ImportReport(snapshot, lineNumber);
    }

    public List<Course> publishedCourses() {
        return published;
    }

    public int processedRecords() {
        return processedRecords;
    }

    /**
     * Результат успешного импорта.
     */
    public record ImportReport(List<Course> courses, int processedRecords) {

        public ImportReport {
            courses = List.copyOf(courses);
        }
    }
}
