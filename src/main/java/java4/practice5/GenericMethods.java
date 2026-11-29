package java4.practice5;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class GenericMethods {
    private GenericMethods() {
    }

    public static <T> T firstOrThrow(List<T> items, String message) {
        Objects.requireNonNull(items, "items");
        if (items.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return items.getFirst();
    }

    public static <T> void swap(List<T> items, int first, int second) {
        Objects.requireNonNull(items, "items");
        Objects.checkIndex(first, items.size());
        Objects.checkIndex(second, items.size());
        T value = items.get(first);
        items.set(first, items.get(second));
        items.set(second, value);
    }

    public static <T, K> Map<K, T> indexBy(List<T> items, Function<? super T, ? extends K> keyFunction) {
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(keyFunction, "keyFunction");
        Map<K, T> result = new LinkedHashMap<>();
        for (T item : items) {
            K key = keyFunction.apply(item);
            T previous = result.putIfAbsent(key, item);
            if (previous != null) {
                throw new IllegalArgumentException("Дублирующийся ключ: " + key);
            }
        }
        return result;
    }

    public static <T extends Comparable<? super T>> T max(List<? extends T> items) {
        Objects.requireNonNull(items, "items");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Список пуст");
        }
        T best = items.getFirst();
        for (T item : items) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    public static void run() {
        Page<Course> page = Page.of(
                List.of(new Course("JAVA-101", "Основы Java", 40), new Course("JAVA-201", "Коллекции", 32)),
                1,
                2,
                5
        );
        Page<String> titles = page.map(Course::title);
        System.out.println("Страница: " + page + ", всего страниц: " + page.totalPages());
        System.out.println("Отображение Page<Course> -> Page<String>: " + titles.items());

        System.out.println("firstOrThrow: " + firstOrThrow(titles.items(), "Нет элементов"));
        try {
            firstOrThrow(List.of(), "Пустая страница");
        } catch (RuntimeException exception) {
            System.out.println("Пустая страница: " + exception.getMessage());
        }

        List<String> letters = new java.util.ArrayList<>(List.of("A", "B", "C"));
        swap(letters, 0, 2);
        System.out.println("swap: " + letters);

        Map<String, Course> byCode = indexBy(page.items(), Course::code);
        System.out.println("indexBy: " + byCode.keySet());
        try {
            indexBy(List.of(new Course("JAVA-101", "A", 1), new Course("JAVA-101", "B", 1)), Course::code);
        } catch (RuntimeException exception) {
            System.out.println("Дубликат: " + exception.getMessage());
        }

        System.out.println("max Integer: " + max(List.of(3, 7, 2)));
        System.out.println("max String: " + max(List.of("Java", "Collections", "Stream")));
        System.out.println("max Version: " + max(List.of(new Version(17, 0), new Version(21, 0), new Version(21, 2))));
    }

    record Version(int major, int minor) implements Comparable<Version> {
        @Override
        public int compareTo(Version other) {
            int byMajor = Integer.compare(major, other.major);
            return byMajor != 0 ? byMajor : Integer.compare(minor, other.minor);
        }
    }
}
