package java4.practice10;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Practice10Test {
    @Test
    @Timeout(10)
    void futureDistinguishesTimeoutCancellationAndCheckedException() {
        FutureDemo.Outcome outcome = FutureDemo.run();
        assertEquals("Callable: 42", outcome.callableResult());
        assertEquals("IOException: проверенная ошибка", outcome.checkedError());
        assertEquals("TimeoutException", outcome.timeout());
        assertEquals("true", outcome.cancelled());
        assertTrue(outcome.resourceClosed());
        assertTrue(outcome.interruptedFlagRestored());
    }

    @Test
    @Timeout(10)
    void pipelineRecordsStagesAndFlattensComposition() {
        CompletableFutureDemo.PipelineReport report = CompletableFutureDemo.run();
        assertEquals("cf-loader-1", report.loadThread());
        assertEquals("cf-loader-1", report.applyThread());
        assertEquals("cf-loader-1", report.acceptThread());
        assertEquals("JAVA-101 | Основы Java | 40 ч", report.card());
        assertEquals("CompletableFuture<List<Enrollment>>", report.flatType());
        assertEquals(2, report.enrollmentCount());
    }

    @Test
    @Timeout(10)
    void allOfPreservesOrderAndReportsPartialFailure() {
        AllOfDemo.BatchReport report = AllOfDemo.run();
        assertEquals(List.of("JAVA-101", "SQL-999", "JAVA-201"), report.requested());
        assertEquals(List.of("Основы Java", "Коллекции"), report.loaded());
        assertEquals(List.of("SQL-999: Курс не найден: SQL-999"), report.errors());
        assertTrue(report.failFast().startsWith("Первый отказ: SQL-999"));
    }

    @Test
    @Timeout(10)
    void executorsAreSeparatedAndBadConfigurationStarvesCpu() {
        ExecutorPolicyDemo.PolicyReport report = ExecutorPolicyDemo.run();
        assertFalse(report.cpuStartedDuringBlock());
        assertEquals(List.of("0", "1", "4", "9"), report.separated().cpuResults());
        assertEquals(4, report.separated().blockingResults().size());
        assertEquals("cpu-1", report.separated().cpuThread());
    }

    @Test
    @Timeout(15)
    void virtualThreadsStartMoreBlockedTasksThanPlatformPool() {
        ThreadComparisonDemo.ComparisonReport report = ThreadComparisonDemo.run();
        assertTrue(report.platform().startedBeforeRelease() > 0);
        assertTrue(report.virtual().startedBeforeRelease() > report.platform().startedBeforeRelease());
        assertTrue(report.platform().allCompleted());
        assertTrue(report.virtual().allCompleted());
    }

    @Test
    @Timeout(10)
    void deadlineCancelsTaskWithoutBudget() {
        DeadlineDemo.DeadlineReport report = DeadlineDemo.run();
        assertEquals("fast", report.fast());
        assertEquals("medium", report.medium());
        assertEquals("cancelled", report.slow());
        assertTrue(report.cancelled());
        assertTrue(report.cancelledWorkStopped());
    }
}
