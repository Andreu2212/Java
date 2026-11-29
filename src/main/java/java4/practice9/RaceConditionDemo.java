package java4.practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class RaceConditionDemo {
    private static final int THREADS = 8;
    private static final int INCREMENTS = 100_000;

    private RaceConditionDemo() {
    }

    public static void run() {
        System.out.println("\n-- Потерянные инкременты --");
        try {
            int plain = runCounter(new PlainCounter());
            int fixed = runCounter(new SynchronizedCounter());
            System.out.println("Ожидалось: " + (THREADS * INCREMENTS));
            System.out.println("Без синхронизации: " + plain);
            System.out.println("С synchronized: " + fixed);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Прервано");
        }
    }

    static int runCounter(Counter counter) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int thread = 0; thread < THREADS; thread++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < INCREMENTS; i++) {
                        counter.increment();
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
            return counter.value();
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Ошибка в потоке", exception.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    interface Counter {
        void increment();

        int value();
    }

    static final class PlainCounter implements Counter {
        private int count;

        @Override
        public void increment() {
            count++;
        }

        @Override
        public int value() {
            return count;
        }
    }

    static final class SynchronizedCounter implements Counter {
        private int count;

        @Override
        public synchronized void increment() {
            count++;
        }

        @Override
        public synchronized int value() {
            return count;
        }
    }
}
