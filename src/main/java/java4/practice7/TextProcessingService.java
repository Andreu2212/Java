package java4.practice7;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.stream.Stream;

public final class TextProcessingService {
    public Stats copyWithStats(Path input, Path output) throws IOException {
        long lines = 0;
        long chars = 0;
        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(
                     output,
                     StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE,
                     StandardOpenOption.TRUNCATE_EXISTING,
                     StandardOpenOption.WRITE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                chars += line.length();
                writer.write(line);
                writer.write('\n');
            }
        }
        return new Stats(lines, chars);
    }

    public long countMatching(Path path, String prefix) throws IOException {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines.filter(line -> line.startsWith(prefix)).count();
        }
    }

    public ImportSummary streamImport(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .map(line -> {
                        String[] parts = line.split(";");
                        if (parts.length != 3) {
                            return new ParsedLine(false, 0);
                        }
                        try {
                            int duration = Integer.parseInt(parts[2].strip());
                            return new ParsedLine(duration > 0, Math.max(0, duration));
                        } catch (NumberFormatException exception) {
                            return new ParsedLine(false, 0);
                        }
                    })
                    .reduce(
                            new ImportSummary(0, 0, 0),
                            (summary, parsed) -> parsed.valid()
                                    ? new ImportSummary(summary.valid() + 1, summary.invalid(), summary.totalHours() + parsed.duration())
                                    : new ImportSummary(summary.valid(), summary.invalid() + 1, summary.totalHours()),
                            (left, right) -> new ImportSummary(
                                    left.valid() + right.valid(),
                                    left.invalid() + right.invalid(),
                                    left.totalHours() + right.totalHours()
                            )
                    );
        }
    }

    public record Stats(long lines, long chars) {
    }

    public record ImportSummary(int valid, int invalid, long totalHours) {
    }

    private record ParsedLine(boolean valid, int duration) {
    }
}
