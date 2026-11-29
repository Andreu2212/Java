package java4.practice9;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public final class EnrollmentCapacityDemo {
    private static final int CAPACITY = 50;
    private static final int ATTEMPTS = 200;

    private EnrollmentCapacityDemo() {
    }

    public static void run() {
        System.out.println("\n-- Ёмкость курса при конкурентной записи --");
        try {
            Result synchronizedResult = run(new SynchronizedCourse(CAPACITY));
            Result atomicResult = run(new AtomicCourse(CAPACITY));
            System.out.println("synchronized: " + synchronizedResult);
            System.out.println("ConcurrentHashMap + AtomicInteger: " + atomicResult);
        } catch (Exception exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    static Result run(CourseCapacity course) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(12);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                String studentId = "s-" + (attempt % 100);
                futures.add(pool.submit(() -> {
                    start.await();
                    return course.enroll(studentId);
                }));
            }
            start.countDown();
            int successes = 0;
            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    successes++;
                }
            }
            return new Result(successes, ATTEMPTS - successes, course.size());
        } finally {
            pool.shutdownNow();
        }
    }

    record Result(int successes, int failures, int size) {
    }

    interface CourseCapacity {
        boolean enroll(String studentId);

        int size();
    }

    static final class SynchronizedCourse implements CourseCapacity {
        private final int capacity;
        private final Set<String> students = new java.util.HashSet<>();

        SynchronizedCourse(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public synchronized boolean enroll(String studentId) {
            if (students.size() >= capacity || students.contains(studentId)) {
                return false;
            }
            students.add(studentId);
            return true;
        }

        @Override
        public synchronized int size() {
            return students.size();
        }
    }

    static final class AtomicCourse implements CourseCapacity {
        private final int capacity;
        private final Set<String> students = ConcurrentHashMap.newKeySet();
        private final AtomicInteger count = new AtomicInteger();

        AtomicCourse(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public boolean enroll(String studentId) {
            if (count.get() >= capacity) {
                return false;
            }
            int after = count.incrementAndGet();
            if (after > capacity) {
                count.decrementAndGet();
                return false;
            }
            if (!students.add(studentId)) {
                count.decrementAndGet();
                return false;
            }
            return true;
        }

        @Override
        public int size() {
            return students.size();
        }
    }
}
