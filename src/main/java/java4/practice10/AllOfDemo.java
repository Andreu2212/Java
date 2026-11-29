package java4.practice10;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AllOfDemo {
    private static final Map<String, String> CATALOG = Map.of(
            "JAVA-101", "Основы Java",
            "JAVA-201", "Коллекции"
    );

    private AllOfDemo() {
    }

    public static BatchReport run() {
        List<String> requested = List.of("JAVA-101", "SQL-999", "JAVA-201");
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            List<CompletableFuture<Outcome>> futures = new ArrayList<>();
            for (String id : requested) {
                futures.add(CompletableFuture.supplyAsync(() -> load(id), executor)
                        .handle((course, error) -> {
                            if (error == null) {
                                return new Outcome(id, course, null);
                            }
                            Throwable cause = error;
                            while (cause instanceof CompletionException && cause.getCause() != null) {
                                cause = cause.getCause();
                            }
                            return new Outcome(id, null, cause.getMessage());
                        }));
            }

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            List<String> loaded = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            String failFast = "OK";
            for (Outcome outcome : futures.stream().map(CompletableFuture::join).toList()) {
                if (outcome.error() == null) {
                    loaded.add(outcome.course().title());
                } else {
                    errors.add(outcome.id() + ": " + outcome.error());
                    if (failFast.equals("OK")) {
                        failFast = "Первый отказ: " + outcome.id() + " — " + outcome.error();
                    }
                }
            }

            return new BatchReport(
                    List.copyOf(requested),
                    List.copyOf(loaded),
                    List.copyOf(errors),
                    failFast
            );
        } finally {
            ThreadFactories.shutdown(executor);
        }
    }

    private static CourseData load(String id) {
        String title = CATALOG.get(id);
        if (title == null) {
            throw new CompletionException(new IOException("Курс не найден: " + id));
        }
        return new CourseData(id, title);
    }

    public record CourseData(String id, String title) {
    }

    public record Outcome(String id, CourseData course, String error) {
    }

    public record BatchReport(List<String> requested, List<String> loaded, List<String> errors, String failFast) {
    }
}
