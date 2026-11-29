package java4.practice5;

import java.util.List;
import java.util.Set;

public final class Practice5 {
    private Practice5() {
    }

    public static void run() {
        System.out.println("\n=== Практика 5. Generics и коллекции ===");
        CollectionDemos.run();

        System.out.println("\n-- Page<T> --");
        GenericMethods.run();

        System.out.println("\n-- Репозиторий --");
        Repository<String, Course> repository = new InMemoryRepository<>();
        repository.save("JAVA-101", new Course("JAVA-101", "Основы Java", 40));
        repository.save("JAVA-201", new Course("JAVA-201", "Коллекции", 32));
        System.out.println("findAll: " + repository.findAll());
        try {
            repository.save("JAVA-101", new Course("JAVA-101", "Дубликат", 40));
        } catch (RuntimeException exception) {
            System.out.println("Повторный save: " + exception.getMessage());
        }
        System.out.println("delete: " + repository.delete("JAVA-201") + ", size: " + repository.size());

        System.out.println("\n-- Инвертированный индекс --");
        InvertedIndex index = new InvertedIndex();
        index.addCourse("JAVA-101", Set.of("java", "основы", "backend"));
        index.addCourse("JAVA-201", Set.of("java", "коллекции", "backend"));
        index.addCourse("JAVA-301", Set.of("java", "stream", "backend"));
        System.out.println("По тегу java: " + index.findByTag("java"));
        System.out.println("java + backend: " + index.findByAllTags("java", "backend"));
        index.removeCourse("JAVA-201");
        System.out.println("После удаления JAVA-201: " + index.snapshot());

        System.out.println("\n-- LRU-кэш --");
        LruCache<String, Course> cache = new LruCache<>(3);
        cache.put("A", new Course("JAVA-101", "A", 1));
        cache.put("B", new Course("JAVA-201", "B", 1));
        cache.put("C", new Course("JAVA-301", "C", 1));
        cache.get("A");
        cache.put("D", new Course("JAVA-401", "D", 1));
        System.out.println("Порядок после вытеснения: " + cache.keysInRecencyOrder());
        try {
            cache.put(null, new Course("JAVA-501", "E", 1));
        } catch (RuntimeException exception) {
            System.out.println("null-ключ: " + exception.getClass().getSimpleName());
        }

        System.out.println("\n-- Планировщик пререквизитов --");
        PrerequisiteScheduler<String> scheduler = new PrerequisiteScheduler<>();
        scheduler.addCourse("JAVA-101", List.of());
        scheduler.addCourse("JAVA-201", List.of("JAVA-101"));
        scheduler.addCourse("JAVA-301", List.of("JAVA-201"));
        scheduler.addCourse("JAVA-401", List.of("JAVA-301", "MATH-101"));
        System.out.println("Порядок: " + scheduler.schedule().order());
        System.out.println("Недостающие пререквизиты: " + scheduler.schedule().missingPrerequisites());

        PrerequisiteScheduler<String> cyclic = new PrerequisiteScheduler<>();
        cyclic.addCourse("A", List.of("B"));
        cyclic.addCourse("B", List.of("C"));
        cyclic.addCourse("C", List.of("A"));
        System.out.println("Цикл: " + cyclic.schedule().cycle());
    }
}
