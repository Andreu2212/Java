package java4.practice8;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Practice8Test {
    private List<Course> courses() {
        return List.of(
                new Course("JAVA-201", "РљРѕР»Р»РµРєС†РёРё", "INTERMEDIATE", 32, List.of("collections", "generics")),
                new Course("JAVA-101", "РћСЃРЅРѕРІС‹ Java", "BEGINNER", 40, List.of("syntax", "oop")),
                new Course("JAVA-301", "Stream API", "ADVANCED", 24, List.of("stream", "collections"))
        );
    }

    @Test
    void sortingIsStableAndDoesNotMutateSource() {
        List<Course> source = courses();
        List<Course> sorted = StreamReports.sortedCourses(source);
        assertEquals(List.of("JAVA-301", "JAVA-101", "JAVA-201"), sorted.stream().map(Course::code).toList());
        assertEquals("JAVA-201", source.getFirst().code());
    }

    @Test
    void topicsAreInvertedAndDeduplicated() {
        var index = StreamReports.topicsToCourses(courses());
        assertEquals(List.of("JAVA-201", "JAVA-301"), index.get("collections"));
    }

    @Test
    void customStatsMatchesSummarizing() {
        var custom = StreamReports.statsWithCustomCollector(courses());
        var standard = StreamReports.statsWithSummarizing(courses());
        assertEquals(standard, custom);
        assertEquals(32.0, custom.average(), 0.0001);
    }

    @Test
    void onePassReportFindsDuplicatesAndTopCourses() {
        var report = StreamReports.onePassReport(List.of(
                new EnrollmentEvent("s-1", "JAVA-101", "BEGINNER", true),
                new EnrollmentEvent("s-1", "JAVA-101", "BEGINNER", true),
                new EnrollmentEvent("s-2", "JAVA-201", "INTERMEDIATE", false),
                new EnrollmentEvent("s-3", "JAVA-201", "INTERMEDIATE", true)
        ));
        assertEquals(4, report.totalEvents());
        assertEquals(3, report.uniqueStudents());
        assertEquals(1, report.anomalies().size());
        assertTrue(report.anomalies().getFirst().contains("s-1@JAVA-101"));
        assertEquals("JAVA-101", report.topCourses().getFirst());
        assertEquals(1.0, report.byCourse().get("JAVA-101").completionRate(), 0.0001);
    }
}

