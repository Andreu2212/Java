package java4.practice8;

import java.util.List;

public final class Practice8 {
    private Practice8() {
    }

    public static void run() {
        System.out.println("\n=== Практика 8. Stream API ===");
        StreamReports.run();

        System.out.println("\n-- Отчёт по событиям за один проход --");
        List<EnrollmentEvent> events = List.of(
                new EnrollmentEvent("s-1", "JAVA-101", "BEGINNER", true),
                new EnrollmentEvent("s-2", "JAVA-101", "BEGINNER", true),
                new EnrollmentEvent("s-3", "JAVA-101", "BEGINNER", false),
                new EnrollmentEvent("s-1", "JAVA-201", "INTERMEDIATE", true),
                new EnrollmentEvent("s-4", "JAVA-201", "INTERMEDIATE", false),
                new EnrollmentEvent("s-5", "JAVA-301", "ADVANCED", true),
                new EnrollmentEvent("s-6", "JAVA-301", "ADVANCED", true),
                new EnrollmentEvent("s-6", "JAVA-301", "ADVANCED", true),
                new EnrollmentEvent("s-7", "JAVA-401", "EXPERT", false),
                new EnrollmentEvent("s-8", "SQL-101", "BEGINNER", true),
                new EnrollmentEvent("s-1", "JAVA-101", "BEGINNER", true)
        );
        StreamReports.HubReport report = StreamReports.onePassReport(events);
        System.out.println("Событий: " + report.totalEvents() + ", студентов: " + report.uniqueStudents());
        System.out.println("По курсам: " + report.byCourse());
        System.out.println("Топ-3: " + report.topCourses());
        System.out.println("Уровни: " + report.levelDistribution());
        System.out.println("Аномалии: " + report.anomalies());
        System.out.println("Общий процент завершения: " + report.overallCompletionRate());
    }
}
