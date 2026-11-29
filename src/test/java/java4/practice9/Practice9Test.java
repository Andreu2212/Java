package java4.practice9;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Practice9Test {
    @Test
    @Timeout(10)
    void atomicCourseNeverExceedsCapacity() throws Exception {
        EnrollmentCapacityDemo.Result result = EnrollmentCapacityDemo.run(
                new EnrollmentCapacityDemo.AtomicCourse(25)
        );
        assertEquals(25, result.successes());
        assertEquals(25, result.size());
        assertEquals(175, result.failures());
    }

    @Test
    @Timeout(10)
    void synchronizedCourseNeverExceedsCapacity() throws Exception {
        EnrollmentCapacityDemo.Result result = EnrollmentCapacityDemo.run(
                new EnrollmentCapacityDemo.SynchronizedCourse(25)
        );
        assertEquals(25, result.successes());
        assertEquals(25, result.size());
    }

    @Test
    @Timeout(10)
    void concurrentSessionCreationReturnsSameInstance() throws Exception {
        SessionRegistry registry = new SessionRegistry();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<SessionRegistry.Session> first = pool.submit(() -> {
                start.await();
                return registry.create("token", "s-1");
            });
            Future<SessionRegistry.Session> second = pool.submit(() -> {
                start.await();
                return registry.create("token", "s-2");
            });
            start.countDown();
            assertSame(first.get(), second.get());
            assertEquals(1, registry.size());
            assertTrue(registry.find("token").isPresent());
        } finally {
            pool.shutdownNow();
        }
    }
}
