package java4.practice7;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CatalogImporter {
    public ImportReport importPartial(Path path) throws IOException {
        List<Course> imported = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String raw = line;
                String stripped = line.strip();
                if (stripped.isEmpty() || stripped.startsWith("#")) {
                    continue;
                }
                String[] parts = stripped.split(";", -1);
                if (parts.length != 3) {
                    errors.add(new ImportError(lineNumber, raw, "Ожидалось 3 поля"));
                    continue;
                }
                try {
                    String code = parts[0].strip();
                    String title = parts[1].strip();
                    int duration = Integer.parseInt(parts[2].strip());
                    Course course = new Course(code, title, duration, "BEGINNER");
                    if (!seen.add(course.code())) {
                        errors.add(new ImportError(lineNumber, raw, "Дублирующийся код " + course.code()));
                    } else {
                        imported.add(course);
                    }
                } catch (RuntimeException exception) {
                    errors.add(new ImportError(lineNumber, raw, exception.getMessage()));
                }
            }
        }
        return new ImportReport(List.copyOf(imported), List.copyOf(errors));
    }

    public List<Course> importStrict(Path path) throws IOException, CatalogImportException {
        ImportReport report = importPartial(path);
        if (!report.errors().isEmpty()) {
            throw new CatalogImportException(report);
        }
        return report.imported();
    }

    public record ImportError(int lineNumber, String raw, String message) {
    }

    public record ImportReport(List<Course> imported, List<ImportError> errors) {
        public boolean hasErrors() {
            return !errors.isEmpty();
        }
    }
}
