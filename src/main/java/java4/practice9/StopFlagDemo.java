package java4.practice9;

public final class StopFlagDemo {
    private StopFlagDemo() {
    }

    public static void run() {
        System.out.println("\n-- Флаг остановки и видимость --");
        PlainWorker plain = new PlainWorker();
        Thread plainThread = new Thread(plain, "plain-worker");
        plainThread.setDaemon(true);
        plainThread.start();
        sleep(50);
        plain.stop();
        join(plainThread, 500);
        System.out.println("Без volatile: остановлен = " + !plainThread.isAlive() + ", итераций = " + plain.iterations());

        VolatileWorker visible = new VolatileWorker();
        Thread visibleThread = new Thread(visible, "volatile-worker");
        visibleThread.setDaemon(true);
        visibleThread.start();
        sleep(50);
        visible.stop();
        join(visibleThread, 1000);
        System.out.println("С volatile: остановлен = " + !visibleThread.isAlive() + ", итераций = " + visible.iterations());
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void join(Thread thread, long millis) {
        try {
            thread.join(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    static final class PlainWorker implements Runnable {
        private boolean running = true;
        private long iterations;

        @Override
        public void run() {
            while (running) {
                iterations++;
                if ((iterations & 0xFFFFF) == 0) {
                    Thread.onSpinWait();
                }
            }
        }

        void stop() {
            running = false;
        }

        long iterations() {
            return iterations;
        }
    }

    static final class VolatileWorker implements Runnable {
        private volatile boolean running = true;
        private long iterations;

        @Override
        public void run() {
            while (running) {
                iterations++;
                if ((iterations & 0xFFFFF) == 0) {
                    Thread.onSpinWait();
                }
            }
        }

        void stop() {
            running = false;
        }

        long iterations() {
            return iterations;
        }
    }
}
