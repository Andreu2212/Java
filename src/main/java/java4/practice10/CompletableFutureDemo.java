package java4.practice10;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public final class CompletableFutureDemo {
    private CompletableFutureDemo() {
    }

    public static PipelineReport run() {
        ExecutorService loader = Executors.newSingleThreadExecutor(ThreadFactories.named("cf-loader"));
        ExecutorService enrollmentPool = Executors.newSingleThreadExecutor(ThreadFactories.named("cf-enroll"));
        try {
            AtomicReference<String> loadThread = new AtomicReference<>();
            AtomicReference<String> applyThread = new AtomicReference<>();
            AtomicReference<String> acceptThread = new AtomicReference<>();
            StringBuilder accepted = new StringBuilder();
            CountDownLatch releaseCard = new CountDownLatch(1);

            CompletableFuture<CourseCard> loaded = CompletableFuture.supplyAsync(() -> {
                loadThread.set(Thread.currentThread().getName());
                try {
                    releaseCard.await();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("pipeline interrupted", exception);
                }
                return new CourseCard("JAVA-101", "Основы Java", 40);
            }, loader);
            CompletableFuture<String> formatted = loaded.thenApply(card -> {
                applyThread.set(Thread.currentThread().getName());
                return card.code() + " | " + card.title() + " | " + card.hours() + " ч";
            });
            CompletableFuture<Void> acceptedFuture = formatted.thenAccept(text -> {
                acceptThread.set(Thread.currentThread().getName());
                accepted.append(text);
            });
            releaseCard.countDown();
            acceptedFuture.join();

            CompletableFuture<User> user = CompletableFuture.supplyAsync(
                    () -> new User("s-1", "Андрей"),
                    loader
            );
            CompletableFuture<List<Enrollment>> flat = user.thenCompose(value ->
                    CompletableFuture.supplyAsync(() -> loadEnrollments(value.id()), enrollmentPool)
            );
            List<Enrollment> enrollments = flat.join();

            return new PipelineReport(
                    "cf-loader + cf-enroll",
                    loadThread.get(),
                    applyThread.get(),
                    acceptThread.get(),
                    accepted.toString(),
                    "CompletableFuture<List<Enrollment>>",
                    enrollments.size()
            );
        } finally {
            ThreadFactories.shutdown(loader);
            ThreadFactories.shutdown(enrollmentPool);
        }
    }

    private static List<Enrollment> loadEnrollments(String studentId) {
        return List.of(
                new Enrollment(studentId, "JAVA-101"),
                new Enrollment(studentId, "SQL-101")
        );
    }

    public record PipelineReport(
            String executors,
            String loadThread,
            String applyThread,
            String acceptThread,
            String card,
            String flatType,
            int enrollmentCount
    ) {
    }

    public record CourseCard(String code, String title, int hours) {
    }

    public record User(String id, String name) {
    }

    public record Enrollment(String studentId, String courseCode) {
    }
}
