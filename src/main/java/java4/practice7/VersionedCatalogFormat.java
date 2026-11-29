package java4.practice7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

public final class VersionedCatalogFormat {
    private static final String MAGIC = "CATALOG";
    private static final int CURRENT_VERSION = 2;

    public void write(Path path, List<Course> courses) throws IOException {
        StringBuilder payload = new StringBuilder();
        for (Course course : courses) {
            payload.append(course.code()).append('|')
                    .append(course.title()).append('|')
                    .append(course.durationHours()).append('|')
                    .append(course.level()).append('\n');
        }
        long checksum = checksum(payload.toString());
        String content = MAGIC + ";" + CURRENT_VERSION + ";" + checksum + "\n" + payload;
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    public void writeLegacy(Path path, List<Course> courses) throws IOException {
        StringBuilder payload = new StringBuilder();
        for (Course course : courses) {
            payload.append(course.code()).append('|')
                    .append(course.title()).append('|')
                    .append(course.durationHours()).append('\n');
        }
        Files.writeString(path, MAGIC + ";1\n" + payload, StandardCharsets.UTF_8);
    }

    public List<Course> read(Path path) throws IOException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        int firstNewline = content.indexOf('\n');
        if (firstNewline < 0) {
            throw new IOException("Отсутствует заголовок каталога");
        }
        String header = content.substring(0, firstNewline);
        String payload = content.substring(firstNewline + 1);
        String[] headerParts = header.split(";");
        if (headerParts.length < 2 || !MAGIC.equals(headerParts[0])) {
            throw new IOException("Неверная сигнатура каталога");
        }

        int version;
        try {
            version = Integer.parseInt(headerParts[1]);
        } catch (NumberFormatException exception) {
            throw new IOException("Неверная версия каталога", exception);
        }
        if (version > CURRENT_VERSION) {
            throw new IOException("Каталог создан более новой версией: " + version);
        }

        if (version == 2) {
            if (headerParts.length != 3) {
                throw new IOException("Отсутствует контрольная сумма");
            }
            long expected;
            try {
                expected = Long.parseLong(headerParts[2]);
            } catch (NumberFormatException exception) {
                throw new IOException("Неверная контрольная сумма", exception);
            }
            if (checksum(payload) != expected) {
                throw new IOException("Контрольная сумма не совпадает");
            }
        }

        List<Course> courses = new ArrayList<>();
        String[] lines = payload.split("\\n");
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split("\\|", -1);
            if (version == 1) {
                if (fields.length != 3) {
                    throw new IOException("Неверная запись версии 1: " + line);
                }
                courses.add(new Course(fields[0], fields[1], Integer.parseInt(fields[2]), "BEGINNER"));
            } else {
                if (fields.length != 4) {
                    throw new IOException("Неверная запись версии 2: " + line);
                }
                courses.add(new Course(fields[0], fields[1], Integer.parseInt(fields[2]), fields[3]));
            }
        }
        return List.copyOf(courses);
    }

    private static long checksum(String payload) {
        CRC32 crc = new CRC32();
        crc.update(payload.getBytes(StandardCharsets.UTF_8));
        return crc.getValue();
    }
}
