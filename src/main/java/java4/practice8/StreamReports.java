package java4.practice8;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public final class StreamReports {
    private StreamReports() {
    }

    public static List<Course> sortedCourses(List<Course> courses) {
        return courses.stream()
                .sorted(Comparator.comparing(Course::level)
                        .thenComparing(Course::title)
                        .thenComparing(Course::code))
                .toList();
    }

    public static Map<String, List<String>> topicsToCourses(List<Course> courses) {
        Map<String, List<String>> result = new TreeMap<>();
        courses.stream()
                .flatMap(course -> course.topics().stream().map(topic -> Map.entry(topic, course.code())))
                .forEach(entry -> result.computeIfAbsent(entry.getKey(), ignored -> new ArrayList<>()).add(entry.getValue()));
        result.replaceAll((topic, codes) -> codes.stream().distinct().sorted().toList());
        return Map.copyOf(result);
    }

    public static int totalDuration(List<Course> courses) {
        return courses.stream().mapToInt(Course::durationHours).sum();
    }

    public static int reducedDuration(List<Course> courses, int identity) {
        return courses.stream().reduce(identity, (left, course) -> left + course.durationHours(), Integer::sum);
    }

    public static Map<String, LevelSummary> summaryByLevel(List<Course> courses) {
        return courses.stream().collect(Collectors.groupingBy(
                Course::level,
                TreeMap::new,
                Collectors.teeing(
                        Collectors.counting(),
                        Collectors.summingInt(Course::durationHours),
                        LevelSummary::new
                )
        ));
    }

    public static Optional<Course> longestCourse(List<Course> courses) {
        return courses.stream().max(Comparator.comparingInt(Course::durationHours));
    }

    public static Stats statsWithCustomCollector(List<Course> courses) {
        return courses.stream().collect(statsCollector());
    }

    public static Stats statsWithSummarizing(List<Course> courses) {
        var summary = courses.stream().collect(Collectors.summarizingInt(Course::durationHours));
        return new Stats(summary.getCount(), summary.getSum(), summary.getMin(), summary.getMax());
    }

    public static Collector<Course, ?, Stats> statsCollector() {
        return Collector.of(
                StatsAccumulator::new,
                StatsAccumulator::add,
                StatsAccumulator::merge,
                StatsAccumulator::toStats
        );
    }

    public static HubReport onePassReport(List<EnrollmentEvent> events) {
        return events.stream().collect(Collector.of(
                HubAccumulator::new,
                HubAccumulator::add,
                HubAccumulator::merge,
                HubAccumulator::toReport
        ));
    }

    public static void run() {
        List<Course> courses = List.of(
                new Course("JAVA-301", "Stream API", "ADVANCED", 24, List.of("stream", "lambda", "collections")),
                new Course("JAVA-101", "Основы Java", "BEGINNER", 40, List.of("syntax", "oop")),
                new Course("JAVA-201", "Коллекции", "INTERMEDIATE", 32, List.of("collections", "generics")),
                new Course("SQL-101", "SQL", "BEGINNER", 20, List.of("sql", "data")),
                new Course("JAVA-401", "Архитектура", "ADVANCED", 60, List.of("architecture", "patterns"))
        );
        System.out.println("\n-- Сортировка --");
        List<Course> sorted = sortedCourses(courses);
        System.out.println(sorted);
        System.out.println("Исходный список не изменён: " + courses.getFirst().code());

        System.out.println("\n-- flatMap --");
        System.out.println(topicsToCourses(courses));

        System.out.println("\n-- reduce --");
        System.out.println("Сумма: " + totalDuration(courses));
        System.out.println("С identity 0: " + reducedDuration(courses, 0));
        System.out.println("С неверной identity 100: " + reducedDuration(courses, 100));

        System.out.println("\n-- Группировка за один проход --");
        System.out.println(summaryByLevel(courses));

        System.out.println("\n-- Optional --");
        System.out.println("Самый длинный: " + longestCourse(courses).map(Course::title).orElse("нет"));
        System.out.println("Пустой список: " + longestCourse(List.of()).map(Course::title).orElse("нет"));

        System.out.println("\n-- Свой коллектор --");
        System.out.println("Custom: " + statsWithCustomCollector(courses));
        System.out.println("Summarizing: " + statsWithSummarizing(courses));
    }

    public record LevelSummary(long count, int totalHours) {
    }

    public record Stats(long count, long sum, int min, int max) {
        public double average() {
            return count == 0 ? 0.0 : (double) sum / count;
        }
    }

    public record CourseStat(int total, int completed, double completionRate) {
    }

    public record HubReport(
            int totalEvents,
            int uniqueStudents,
            Map<String, CourseStat> byCourse,
            List<String> topCourses,
            Map<String, Integer> levelDistribution,
            List<String> anomalies,
            double overallCompletionRate
    ) {
    }

    private static final class StatsAccumulator {
        private long count;
        private long sum;
        private int min = Integer.MAX_VALUE;
        private int max = Integer.MIN_VALUE;

        void add(Course course) {
            count++;
            sum += course.durationHours();
            min = Math.min(min, course.durationHours());
            max = Math.max(max, course.durationHours());
        }

        StatsAccumulator merge(StatsAccumulator other) {
            count += other.count;
            sum += other.sum;
            min = Math.min(min, other.min);
            max = Math.max(max, other.max);
            return this;
        }

        Stats toStats() {
            return count == 0
                    ? new Stats(0, 0, 0, 0)
                    : new Stats(count, sum, min, max);
        }
    }

    private static final class HubAccumulator {
        private int totalEvents;
        private final Set<String> students = new HashSet<>();
        private final Map<String, int[]> courseCounts = new HashMap<>();
        private final Map<String, Integer> levels = new HashMap<>();
        private final Set<String> studentCoursePairs = new HashSet<>();
        private final List<String> anomalies = new ArrayList<>();
        private int completedEvents;

        void add(EnrollmentEvent event) {
            totalEvents++;
            students.add(event.studentId());
            levels.merge(event.level(), 1, Integer::sum);
            int[] counts = courseCounts.computeIfAbsent(event.courseCode(), ignored -> new int[2]);
            counts[0]++;
            if (event.completed()) {
                counts[1]++;
                completedEvents++;
            }
            String pair = event.studentId() + "@" + event.courseCode();
            if (!studentCoursePairs.add(pair)) {
                anomalies.add("Повторное событие: " + pair);
            }
            if (!Set.of("BEGINNER", "INTERMEDIATE", "ADVANCED").contains(event.level())) {
                anomalies.add("Неизвестный уровень: " + event.level());
            }
        }

        HubAccumulator merge(HubAccumulator other) {
            totalEvents += other.totalEvents;
            students.addAll(other.students);
            other.courseCounts.forEach((code, counts) -> {
                int[] target = courseCounts.computeIfAbsent(code, ignored -> new int[2]);
                target[0] += counts[0];
                target[1] += counts[1];
            });
            other.levels.forEach((level, count) -> levels.merge(level, count, Integer::sum));
            studentCoursePairs.addAll(other.studentCoursePairs);
            anomalies.addAll(other.anomalies);
            completedEvents += other.completedEvents;
            return this;
        }

        HubReport toReport() {
            Map<String, CourseStat> byCourse = new LinkedHashMap<>();
            courseCounts.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        int total = entry.getValue()[0];
                        int completed = entry.getValue()[1];
                        byCourse.put(entry.getKey(), new CourseStat(total, completed, total == 0 ? 0.0 : (double) completed / total));
                    });
            List<String> topCourses = courseCounts.entrySet().stream()
                    .sorted(Map.Entry.<String, int[]>comparingByValue(Comparator.comparingInt(counts -> counts[0])).reversed()
                            .thenComparing(Map.Entry.comparingByKey()))
                    .limit(3)
                    .map(Map.Entry::getKey)
                    .toList();
            double overall = totalEvents == 0 ? 0.0 : (double) completedEvents / totalEvents;
            return new HubReport(
                    totalEvents,
                    students.size(),
                    Map.copyOf(byCourse),
                    topCourses,
                    Map.copyOf(levels),
                    List.copyOf(anomalies),
                    overall
            );
        }
    }
}
