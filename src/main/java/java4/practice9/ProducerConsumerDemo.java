package java4.practice9;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class ProducerConsumerDemo {
    private ProducerConsumerDemo() {
    }

    public static void run() {
        System.out.println("\n-- Producer/consumer и ExecutorService --");
        BlockingQueue<Task> queue = new ArrayBlockingQueue<>(5);
        Set<String> consumed = java.util.Collections.synchronizedSet(new HashSet<>());
        AtomicInteger threadNumber = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(6, runnable -> {
            Thread thread = new Thread(runnable, "course-worker-" + threadNumber.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });

        int producers = 3;
        int consumers = 2;
        int tasksPerProducer = 5;
        try {
            List<Future<?>> consumerFutures = new java.util.ArrayList<>();
            for (int consumer = 0; consumer < consumers; consumer++) {
                consumerFutures.add(pool.submit(() -> {
                    while (true) {
                        Task task = queue.take();
                        if (task.poison()) {
                            break;
                        }
                        consumed.add(task.id());
                    }
                    return null;
                }));
            }

            List<Future<?>> producerFutures = new java.util.ArrayList<>();
            for (int producer = 0; producer < producers; producer++) {
                int producerId = producer;
                producerFutures.add(pool.submit(() -> {
                    for (int task = 0; task < tasksPerProducer; task++) {
                        queue.put(new Task("p" + producerId + "-t" + task));
                    }
                    return null;
                }));
            }
            for (Future<?> future : producerFutures) {
                future.get();
            }
            for (int consumer = 0; consumer < consumers; consumer++) {
                queue.put(Task.poisonPill());
            }
            for (Future<?> future : consumerFutures) {
                future.get();
            }

            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
            System.out.println("Очередь после завершения: " + queue.size());
            System.out.println("Обработано задач: " + consumed.size() + " из " + (producers * tasksPerProducer));
            System.out.println("Пул завершён: " + pool.isTerminated());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            pool.shutdownNow();
        } catch (ExecutionException exception) {
            System.out.println("Ошибка: " + exception.getCause().getMessage());
            pool.shutdownNow();
        }
    }

    record Task(String id) {
        static Task poisonPill() {
            return new Task(null);
        }

        boolean poison() {
            return id == null;
        }
    }
}
