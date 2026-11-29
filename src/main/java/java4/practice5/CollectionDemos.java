package java4.practice5;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CollectionDemos {
    private CollectionDemos() {
    }

    public static void run() {
        listDemo();
        setDemo();
        mapDemo();
        queueDemo();
        modificationDemo();
        genericsWildcardsDemo();
        collectionChoice();
        keyContractDemo();
    }

    private static void listDemo() {
        System.out.println("\n-- List --");
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("JAVA-101", "Основы Java", 40));
        courses.add(new Course("JAVA-201", "Коллекции", 32));
        courses.add(new Course("JAVA-301", "Stream API", 24));
        courses.add(1, new Course("JAVA-150", "Практикум", 16));
        courses.remove(2);
        System.out.println("Список: " + courses);
        System.out.println("Поиск: " + courses.contains(new Course("JAVA-301", "Stream API", 24)));

        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();
        for (int i = 0; i < 5000; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }
        long arrayStart = System.nanoTime();
        long arraySum = 0;
        for (int i = 0; i < 5000; i++) {
            arraySum += arrayList.get(i);
        }
        long arrayNanos = System.nanoTime() - arrayStart;
        long linkedStart = System.nanoTime();
        long linkedSum = 0;
        for (int i = 0; i < 5000; i++) {
            linkedSum += linkedList.get(i);
        }
        long linkedNanos = System.nanoTime() - linkedStart;
        System.out.println("ArrayList get: " + arrayNanos + " нс, LinkedList get: " + linkedNanos + " нс, суммы " + (arraySum == linkedSum));
    }

    private static void setDemo() {
        System.out.println("\n-- Set --");
        List<Course> raw = List.of(
                new Course("JAVA-101", "Основы Java", 40),
                new Course("java-101", "Основы Java", 40),
                new Course("JAVA-201", "Коллекции", 32)
        );
        Set<Course> unique = new LinkedHashSet<>(raw);
        System.out.println("Исходно: " + raw.size() + ", уникальных: " + unique.size());
        System.out.println("Порядок первого вхождения: " + unique);
    }

    private static void mapDemo() {
        System.out.println("\n-- Map --");
        Map<String, Course> byCode = new LinkedHashMap<>();
        Course first = new Course("JAVA-101", "Основы Java", 40);
        Course duplicate = new Course("JAVA-101", "Другое название", 40);
        byCode.put(first.code(), first);
        Course previous = byCode.putIfAbsent(duplicate.code(), duplicate);
        System.out.println("putIfAbsent вернул существующий: " + previous.title());
        System.out.println("computeIfAbsent: " + byCode.computeIfAbsent("JAVA-201", code -> new Course(code, "Коллекции", 32)).title());
        System.out.println("get/containsKey: " + (byCode.get("JAVA-101") != null) + "/" + byCode.containsKey("JAVA-999"));
        System.out.println("Итоговые ключи: " + byCode.keySet());
    }

    private static void queueDemo() {
        System.out.println("\n-- Queue --");
        Deque<String> queue = new ArrayDeque<>();
        queue.offer("s-1");
        queue.offer("s-2");
        System.out.println("peek: " + queue.peek() + ", poll: " + queue.poll() + ", size: " + queue.size());
        System.out.println("poll непустой: " + queue.poll());
        System.out.println("poll пустой: " + queue.poll());
        try {
            queue.remove();
        } catch (RuntimeException exception) {
            System.out.println("remove на пустой очереди: " + exception.getClass().getSimpleName());
        }
    }

    private static void modificationDemo() {
        System.out.println("\n-- ConcurrentModificationException --");
        List<String> codes = new ArrayList<>(List.of("JAVA-101", "JAVA-201", "JAVA-301"));
        try {
            for (String code : codes) {
                if (code.endsWith("201")) {
                    codes.remove(code);
                }
            }
        } catch (ConcurrentModificationException exception) {
            System.out.println("Удаление в for-each: " + exception.getClass().getSimpleName());
        }

        List<String> fixed = new ArrayList<>(List.of("JAVA-101", "JAVA-201", "JAVA-301"));
        fixed.removeIf(code -> code.endsWith("201"));
        System.out.println("removeIf: " + fixed);
    }

    private static void genericsWildcardsDemo() {
        System.out.println("\n-- PECS --");
        List<Course> courses = new ArrayList<>(List.of(new Course("JAVA-101", "Основы Java", 40)));
        List<Object> objects = new ArrayList<>();
        copy(courses, objects);
        System.out.println("List<? extends Course> читается как Course: " + readFirst(courses).title());
        System.out.println("List<? super Course> принимает Course: " + objects.size());
    }

    private static <T> void copy(List<? extends T> source, List<? super T> target) {
        for (T item : source) {
            target.add(item);
        }
    }

    private static Course readFirst(List<? extends Course> courses) {
        return courses.getFirst();
    }

    private static void collectionChoice() {
        System.out.println("\n-- Выбор коллекции --");
        System.out.println("Уникальные коды с порядком: LinkedHashSet, O(1), порядок вставки");
        System.out.println("Индекс по коду: HashMap, O(1), порядок не гарантирован");
        System.out.println("Очередь заявок: ArrayDeque, O(1) на концах, FIFO");
        System.out.println("Частые вставки в середину: LinkedList, O(1) при известном узле, память выше");
        System.out.println("Сортированный отчёт: TreeMap/TreeSet, O(log n)");
        System.out.println("Кэш с вытеснением: LinkedHashMap accessOrder, O(1)");
    }

    private static void keyContractDemo() {
        System.out.println("\n-- Контракт ключа --");
        MutableCourseKey key = new MutableCourseKey("JAVA-101");
        Set<MutableCourseKey> keys = new HashSet<>();
        keys.add(key);
        key.code = "JAVA-999";
        System.out.println("После изменения поля из hashCode: contains = " + keys.contains(new MutableCourseKey("JAVA-999")));
        System.out.println("Старый ключ всё ещё в множестве: " + keys.size());
    }

    static final class MutableCourseKey {
        private String code;

        MutableCourseKey(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof MutableCourseKey that && Objects.equals(code, that.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }
}
