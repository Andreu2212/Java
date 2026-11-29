package java4.practice7;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BinaryCatalogFormat {
    private static final int MAGIC = 0x43415431;
    private static final int VERSION = 1;
    private static final int MAX_RECORDS = 1_000_000;

    public void write(Path path, List<Course> courses) throws IOException {
        try (DataOutputStream output = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(path)))) {
            output.writeInt(MAGIC);
            output.writeInt(VERSION);
            output.writeInt(courses.size());
            for (Course course : courses) {
                output.writeUTF(course.code());
                output.writeUTF(course.title());
                output.writeInt(course.durationHours());
                output.writeUTF(course.level());
            }
        }
    }

    public List<Course> read(Path path) throws IOException {
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(path)))) {
            int magic = input.readInt();
            if (magic != MAGIC) {
                throw new IOException("Неверная сигнатура файла");
            }
            int version = input.readInt();
            if (version != VERSION) {
                throw new IOException("Неподдерживаемая версия: " + version);
            }
            int count = input.readInt();
            if (count < 0 || count > MAX_RECORDS) {
                throw new IOException("Некорректное количество записей: " + count);
            }
            List<Course> courses = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                String code = input.readUTF();
                String title = input.readUTF();
                int duration = input.readInt();
                String level = input.readUTF();
                courses.add(new Course(code, title, duration, level));
            }
            if (input.available() > 0) {
                throw new IOException("Лишние байты после записей: " + input.available());
            }
            return List.copyOf(courses);
        } catch (EOFException exception) {
            throw new IOException("Файл обрезан", exception);
        }
    }
}
