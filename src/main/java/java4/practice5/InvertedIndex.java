package java4.practice5;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class InvertedIndex {
    private final Map<String, Set<String>> coursesByTag = new TreeMap<>();
    private final Map<String, Set<String>> tagsByCourse = new HashMap<>();

    public void addCourse(String courseCode, Set<String> tags) {
        String code = normalizeCode(courseCode);
        removeCourse(code);
        Set<String> normalizedTags = new TreeSet<>();
        for (String tag : tags) {
            String normalized = normalizeTag(tag);
            normalizedTags.add(normalized);
            coursesByTag.computeIfAbsent(normalized, ignored -> new TreeSet<>()).add(code);
        }
        tagsByCourse.put(code, normalizedTags);
    }

    public void removeCourse(String courseCode) {
        String code = normalizeCode(courseCode);
        Set<String> oldTags = tagsByCourse.remove(code);
        if (oldTags == null) {
            return;
        }
        for (String tag : oldTags) {
            Set<String> courses = coursesByTag.get(tag);
            if (courses != null) {
                courses.remove(code);
                if (courses.isEmpty()) {
                    coursesByTag.remove(tag);
                }
            }
        }
    }

    public Set<String> findByTag(String tag) {
        return Set.copyOf(coursesByTag.getOrDefault(normalizeTag(tag), Set.of()));
    }

    public Set<String> findByAllTags(String... tags) {
        if (tags.length == 0) {
            return Set.of();
        }
        Set<String> result = null;
        for (String tag : tags) {
            Set<String> courses = coursesByTag.getOrDefault(normalizeTag(tag), Set.of());
            if (result == null) {
                result = new TreeSet<>(courses);
            } else {
                result.retainAll(courses);
            }
        }
        return Set.copyOf(result);
    }

    public Map<String, Set<String>> snapshot() {
        return Map.copyOf(coursesByTag);
    }

    private static String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Код курса обязателен");
        }
        return code.strip().toUpperCase(Locale.ROOT);
    }

    private static String normalizeTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new IllegalArgumentException("Тег обязателен");
        }
        return tag.strip().toLowerCase(Locale.ROOT);
    }
}
