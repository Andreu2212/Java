package java4.practice10;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class FutureDemo {
    private FutureDemo() {
    }

    public static Outcome run() {
        ExecutorService pool = Executors.newFixedThreadPool(3, ThreadFactories.named("future"));
        try {
            AtomicReference<String> runnableResult = new AtomicReference<>();
            Future<?> runnableFuture = pool.submit((Runnable) () -> runnableResult.set("побочный эффект"));
            String runnableValue = String.valueOf(runnableFuture.get());

            Future<String> callableFuture = pool.submit(() -> "Callable: 42");
            String callableResult = callableFuture.get();

            Future<String> checkedFuture = pool.submit((Callable<String>) () -> {
                throw new IOException("проверенная ошибка");
            });
            String checkedError;
            try {
                checkedFuture.get();
                checkedError = "отсутствует";
            } catch (ExecutionException exception) {
                checkedError = exception.getCause().getClass().getSimpleName() + ": " + exception.getCause().getMessage();
            }

            SlowCallable slow = new SlowCallable();
            Future<String> timeoutFuture = pool.submit(slow);
            String timeout;
            try {
                timeoutFuture.get(30, TimeUnit.MILLISECONDS);
                timeout = "завершилось слишком быстро";
            } catch (TimeoutException exception) {
                timeout = "TimeoutException";
            }

            boolean cancelled = timeoutFuture.cancel(true);
            slow.awaitFinished();
            return new Outcome(
                    runnableValue,
                    callableResult,
                    checkedError,
                    timeout,
                    String.valueOf(cancelled),
                    slow.resourceClosed(),
                    slow.interruptedFlagRestored()
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("future demo interrupted", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("future demo failed", exception);
        } finally {
            ThreadFactories.shutdown(pool);
        }
    }

    public record Outcome(
            String runnableResult,
            String callableResult,
            String checkedError,
            String timeout,
            String cancelled,
            boolean resourceClosed,
            boolean interruptedFlagRestored
    ) {
    }

    private static final class SlowCallable implements Callable<String> {
        private final CountDownLatch finished = new CountDownLatch(1);
        private final AtomicBoolean closed = new AtomicBoolean();
        private final AtomicBoolean interruptedFlagRestored = new AtomicBoolean();

        @Override
        public String call() {
            try (CloseableResource resource = new CloseableResource(closed)) {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(5);
                }
                return "прервано";
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                interruptedFlagRestored.set(true);
                return "interrupt перехвачен";
            } finally {
                finished.countDown();
            }
        }

        void awaitFinished() {
            try {
                finished.await(1, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }

        boolean resourceClosed() {
            return closed.get();
        }

        boolean interruptedFlagRestored() {
            return interruptedFlagRestored.get();
        }
    }

    private static final class CloseableResource implements AutoCloseable {
        private final AtomicBoolean closed;

        private CloseableResource(AtomicBoolean closed) {
            this.closed = closed;
        }

        @Override
        public void close() {
            closed.set(true);
        }
    }
}
