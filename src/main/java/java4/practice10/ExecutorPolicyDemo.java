package java4.practice10;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ExecutorPolicyDemo {
    private ExecutorPolicyDemo() {
    }

    public static PolicyReport run() {
        return new PolicyReport(
                demonstrateStarvation(),
                runSeparatedExecutors()
        );
    }

    private static boolean demonstrateStarvation() {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch cpuStarted = new CountDownLatch(1);
        ExecutorService starved = Executors.newFixedThreadPool(1, ThreadFactories.named("starved"));
        try {
            starved.submit((Callable<String>) () -> {
                release.await();
                return "blocking";
            });
            starved.submit((Callable<String>) () -> {
                cpuStarted.countDown();
                return "cpu";
            });
            boolean startedDuringBlock = cpuStarted.await(100, TimeUnit.MILLISECONDS);
            release.countDown();
            return startedDuringBlock;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            release.countDown();
            ThreadFactories.shutdown(starved);
        }
    }

    private static SeparatedReport runSeparatedExecutors() {
        int cpuThreads = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors()));
        ExecutorService cpu = Executors.newFixedThreadPool(cpuThreads, ThreadFactories.named("cpu"));
        ExecutorService blocking = Executors.newVirtualThreadPerTaskExecutor();
        CountDownLatch gate = new CountDownLatch(1);
        AtomicReference<String> cpuThread = new AtomicReference<>();
        AtomicReference<String> blockingThread = new AtomicReference<>();
        try {
            List<Future<String>> cpuFutures = new ArrayList<>();
            for (int task = 0; task < 4; task++) {
                int value = task;
                cpuFutures.add(cpu.submit(() -> {
                    cpuThread.compareAndSet(null, Thread.currentThread().getName());
                    return Integer.toString(value * value);
                }));
            }

            List<Future<String>> blockingFutures = new ArrayList<>();
            for (int task = 0; task < 4; task++) {
                int value = task;
                blockingFutures.add(blocking.submit(() -> {
                    gate.await();
                    String name = Thread.currentThread().getName();
                    blockingThread.compareAndSet(null, name.isEmpty() ? "virtual" : name);
                    return "загрузка-" + value;
                }));
            }
            gate.countDown();

            List<String> cpuResults = new ArrayList<>();
            for (Future<String> future : cpuFutures) {
                cpuResults.add(future.get());
            }
            List<String> blockingResults = new ArrayList<>();
            for (Future<String> future : blockingFutures) {
                blockingResults.add(future.get());
            }

            return new SeparatedReport(
                    "cpu=" + cpuThreads + ", blocking=virtual-thread-per-task",
                    cpuThread.get(),
                    blockingThread.get(),
                    cpuResults,
                    blockingResults
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("executor policy interrupted", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("executor policy failed", exception);
        } finally {
            gate.countDown();
            ThreadFactories.shutdown(cpu);
            ThreadFactories.shutdown(blocking);
        }
    }

    public record PolicyReport(boolean cpuStartedDuringBlock, SeparatedReport separated) {
    }

    public record SeparatedReport(
            String sizing,
            String cpuThread,
            String blockingThread,
            List<String> cpuResults,
            List<String> blockingResults
    ) {
    }
}
