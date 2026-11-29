package java4.practice10;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class ThreadComparisonDemo {
    private ThreadComparisonDemo() {
    }

    public static ComparisonReport run() {
        return new ComparisonReport(
                experiment(false, 2000, 64),
                experiment(true, 2000, 2000)
        );
    }

    private static Experiment experiment(boolean virtual, int taskCount, int threads) {
        CountDownLatch gate = new CountDownLatch(1);
        AtomicInteger started = new AtomicInteger();
        ExecutorService executor = virtual
                ? Executors.newVirtualThreadPerTaskExecutor()
                : Executors.newFixedThreadPool(threads, ThreadFactories.named("platform"));
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int task = 0; task < taskCount; task++) {
                int value = task;
                futures.add(executor.submit((Callable<Integer>) () -> {
                    started.incrementAndGet();
                    gate.await();
                    return value;
                }));
            }

            Thread.sleep(50);
            int startedBeforeRelease = started.get();
            long begin = System.nanoTime();
            gate.countDown();
            boolean allCompleted = true;
            for (Future<Integer> future : futures) {
                try {
                    future.get();
                } catch (Exception exception) {
                    allCompleted = false;
                }
            }
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
            return new Experiment(
                    virtual ? "virtual" : "platform",
                    taskCount,
                    threads,
                    startedBeforeRelease,
                    elapsedMillis,
                    allCompleted
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("thread comparison interrupted", exception);
        } finally {
            gate.countDown();
            ThreadFactories.shutdown(executor);
        }
    }

    public record ComparisonReport(Experiment platform, Experiment virtual) {
    }

    public record Experiment(
            String mode,
            int tasks,
            int threads,
            int startedBeforeRelease,
            long elapsedMillis,
            boolean allCompleted
    ) {
    }
}
