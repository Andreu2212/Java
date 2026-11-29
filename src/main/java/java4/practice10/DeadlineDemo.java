package java4.practice10;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

public final class DeadlineDemo {
    private static final long BUDGET_NANOS = TimeUnit.MILLISECONDS.toNanos(350);
    private static final long CANCEL_THRESHOLD_NANOS = TimeUnit.MILLISECONDS.toNanos(250);

    private DeadlineDemo() {
    }

    public static DeadlineReport run() {
        long start = System.nanoTime();
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            Future<String> fast = executor.submit(() -> work("fast", 20));
            String fastResult = fast.get(remaining(start), TimeUnit.NANOSECONDS);

            Future<String> medium = executor.submit(() -> work("medium", 120));
            String mediumResult = medium.get(remaining(start), TimeUnit.NANOSECONDS);

            long remainingBeforeSlow = remaining(start);
            AtomicBoolean stopped = new AtomicBoolean();
            CountDownLatch slowStarted = new CountDownLatch(1);
            CountDownLatch slowFinished = new CountDownLatch(1);
            Future<String> slow = executor.submit((Callable<String>) () -> {
                slowStarted.countDown();
                try {
                    Thread.sleep(400);
                    return "slow";
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    stopped.set(true);
                    return "stopped";
                } finally {
                    slowFinished.countDown();
                }
            });

            slowStarted.await(50, TimeUnit.MILLISECONDS);
            String slowResult;
            if (remainingBeforeSlow < CANCEL_THRESHOLD_NANOS) {
                slow.cancel(true);
                slowFinished.await(1, TimeUnit.SECONDS);
                slowResult = "cancelled";
            } else {
                slowResult = slow.get(remainingBeforeSlow, TimeUnit.NANOSECONDS);
            }

            return new DeadlineReport(
                    TimeUnit.NANOSECONDS.toMillis(BUDGET_NANOS),
                    fastResult,
                    mediumResult,
                    slowResult,
                    TimeUnit.NANOSECONDS.toMillis(remainingBeforeSlow),
                    slow.isCancelled(),
                    stopped.get()
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("deadline demo interrupted", exception);
        } catch (TimeoutException exception) {
            throw new IllegalStateException("deadline exceeded", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("deadline demo failed", exception);
        } finally {
            ThreadFactories.shutdown(executor);
        }
    }

    private static String work(String name, long millis) throws InterruptedException {
        Thread.sleep(millis);
        return name;
    }

    private static long remaining(long start) {
        return Math.max(1L, BUDGET_NANOS - (System.nanoTime() - start));
    }

    public record DeadlineReport(
            long budgetMillis,
            String fast,
            String medium,
            String slow,
            long remainingBeforeSlowMillis,
            boolean cancelled,
            boolean cancelledWorkStopped
    ) {
    }
}
