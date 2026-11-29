package java4.practice9;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Practice9 {
    private Practice9() {
    }

    public static void run() {
        System.out.println("\n=== Практика 9. Многопоточность ===");
        RaceConditionDemo.run();
        StopFlagDemo.run();
        sessionDemo();
        ProducerConsumerDemo.run();
        EnrollmentCapacityDemo.run();
        System.out.println("\nJUnit-тесты практики 9: src/test/java/java4/practice9/");
    }

    private static void sessionDemo() {
        System.out.println("\n-- ConcurrentHashMap: реестр сессий --");
        SessionRegistry registry = new SessionRegistry();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<SessionRegistry.Session> first = pool.submit(() -> {
                start.await();
                return registry.create("token-1", "s-1");
            });
            Future<SessionRegistry.Session> second = pool.submit(() -> {
                start.await();
                return registry.create("token-1", "s-2");
            });
            start.countDown();
            SessionRegistry.Session firstSession = first.get();
            SessionRegistry.Session secondSession = second.get();
            System.out.println("Один и тот же объект: " + (firstSession == secondSession));
            System.out.println("Студент: " + firstSession.studentId() + ", размер: " + registry.size());
        } catch (Exception exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        } finally {
            pool.shutdownNow();
        }
    }
}
