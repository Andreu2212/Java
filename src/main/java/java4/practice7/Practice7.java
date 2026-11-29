package java4.practice7;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class Practice7 {
    private Practice7() {
    }

    public static void run() {
        System.out.println("\n=== Практика 7. Файлы и потоки ввода-вывода ===");
        Path directory = null;
        try {
            directory = Files.createTempDirectory("java-course-practice7-");
            runDemos(directory);
        } catch (IOException exception) {
            System.out.println("Ошибка ввода-вывода: " + exception.getMessage());
        } finally {
            deleteRecursively(directory);
        }
    }

    private static void runDemos(Path directory) throws IOException {
        Path text = directory.resolve("catalog.txt");
        CatalogFileService files = new CatalogFileService();
        files.writeText(text, "JAVA-101;Основы Java;40\nJAVA-201;Коллекции;32\n");
        System.out.println("\n-- Чтение и запись строк --");
        System.out.println(files.readText(text));
        try {
            files.readText(directory.resolve("missing.txt"));
        } catch (NoSuchFileException exception) {
            System.out.println("Нет файла: " + exception.getFile());
        }
        try {
            files.readText(directory);
        } catch (IOException exception) {
            System.out.println("Каталог вместо файла: " + exception.getClass().getSimpleName());
        }

        Path copy = directory.resolve("copy.txt");
        TextProcessingService textService = new TextProcessingService();
        TextProcessingService.Stats stats = textService.copyWithStats(text, copy);
        System.out.println("\n-- BufferedReader/BufferedWriter --");
        System.out.println("Скопировано строк: " + stats.lines() + ", символов: " + stats.chars());
        System.out.println("Совпадение: " + files.readText(text).equals(files.readText(copy)));
        System.out.println("Строк с JAVA: " + textService.countMatching(text, "JAVA"));

        Path binary = directory.resolve("catalog.bin");
        BinaryCatalogFormat binaryFormat = new BinaryCatalogFormat();
        List<Course> courses = List.of(
                new Course("JAVA-101", "Основы Java", 40, "BEGINNER"),
                new Course("JAVA-201", "Коллекции", 32, "INTERMEDIATE")
        );
        binaryFormat.write(binary, courses);
        System.out.println("\n-- Бинарный формат --");
        System.out.println("Прочитано: " + binaryFormat.read(binary));
        byte[] bytes = Files.readAllBytes(binary);
        Files.write(binary, Arrays.copyOf(bytes, 10));
        try {
            binaryFormat.read(binary);
        } catch (IOException exception) {
            System.out.println("Обрезанный файл: " + exception.getMessage());
        }

        Path atomic = directory.resolve("atomic.txt");
        AtomicFileWriter atomicWriter = new AtomicFileWriter();
        AtomicFileWriter.MoveResult move = atomicWriter.writeAtomically(atomic, "первая версия");
        atomicWriter.writeAtomically(atomic, "вторая версия");
        System.out.println("\n-- Атомарная замена --");
        System.out.println("Файл: " + move.target().getFileName() + ", atomic: " + move.atomic() + ", содержимое: " + files.readText(atomic));

        Path importFile = directory.resolve("import.txt");
        files.writeText(importFile, """
                # комментарий
                JAVA-101;Основы Java;40
                JAVA-102;Коллекции;abc
                JAVA-101;Дубликат;32
                BROKEN
                JAVA-103;Stream API;24
                """);
        CatalogImporter importer = new CatalogImporter();
        CatalogImporter.ImportReport report = importer.importPartial(importFile);
        System.out.println("\n-- Частичный импорт --");
        System.out.println("Импортировано: " + report.imported().size() + ", ошибок: " + report.errors().size());
        report.errors().forEach(error -> System.out.println("  строка " + error.lineNumber() + ": " + error.message()));
        try {
            importer.importStrict(importFile);
        } catch (CatalogImportException exception) {
            System.out.println("Строгий импорт: " + exception.getMessage());
        }

        Path streamFile = directory.resolve("stream.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(streamFile, StandardCharsets.UTF_8)) {
            for (int i = 0; i < 1000; i++) {
                if (i % 100 == 0) {
                    writer.write("BROKEN LINE");
                } else {
                    writer.write("JAVA-" + i + ";Курс " + i + ";" + (i % 50 + 1));
                }
                writer.newLine();
            }
        }
        System.out.println("\n-- Потоковый импорт --");
        System.out.println(textService.streamImport(streamFile));

        Path versioned = directory.resolve("catalog-v2.txt");
        VersionedCatalogFormat versionedFormat = new VersionedCatalogFormat();
        versionedFormat.write(versioned, courses);
        System.out.println("\n-- Версионированный формат --");
        System.out.println("Версия 2: " + versionedFormat.read(versioned));

        Path legacy = directory.resolve("catalog-v1.txt");
        versionedFormat.writeLegacy(legacy, courses);
        System.out.println("Миграция версии 1: " + versionedFormat.read(legacy));

        String corrupted = files.readText(versioned).replace("JAVA-101", "JAVA-102");
        files.writeText(versioned, corrupted);
        try {
            versionedFormat.read(versioned);
        } catch (IOException exception) {
            System.out.println("Повреждённый файл: " + exception.getMessage());
        }

        Path future = directory.resolve("catalog-v3.txt");
        files.writeText(future, "CATALOG;3;0\n");
        try {
            versionedFormat.read(future);
        } catch (IOException exception) {
            System.out.println("Будущая версия: " + exception.getMessage());
        }
    }

    private static void deleteRecursively(Path directory) {
        if (directory == null) {
            return;
        }
        try (var paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
