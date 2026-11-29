package java4.practice2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SenderDecorators {
    private SenderDecorators() {
    }

    public static void run() {
        FlakySender flaky = new FlakySender(2);
        NotificationSender firstOrder = new LoggingSender(new RetrySender(flaky, 3));
        System.out.println("Порядок Logging(Retry(Flaky)): " + firstOrder.send("student@example.com", "Курс открыт"));
        System.out.println("Лог внешнего декоратора: " + ((LoggingSender) firstOrder).log());

        FlakySender secondFlaky = new FlakySender(2);
        LoggingSender innerLogging = new LoggingSender(secondFlaky);
        NotificationSender secondOrder = new RetrySender(innerLogging, 3);
        System.out.println("Порядок Retry(Logging(Flaky)): " + secondOrder.send("student@example.com", "Курс открыт"));
        System.out.println("Лог внутреннего декоратора: " + innerLogging.log());

        MetricsSender metrics = new MetricsSender(new EmailSender());
        metrics.send("a@example.com", "Первое");
        metrics.send("b@example.com", "Второе");
        System.out.println("Метрики: " + metrics.count());
    }

    static final class LoggingSender implements NotificationSender {
        private final NotificationSender delegate;
        private final List<String> log = new ArrayList<>();

        LoggingSender(NotificationSender delegate) {
            this.delegate = Objects.requireNonNull(delegate, "delegate");
        }

        @Override
        public String send(String recipient, String text) {
            log.add("send(" + recipient + ")");
            String result = delegate.send(recipient, text);
            log.add("done(" + recipient + ")");
            return result;
        }

        List<String> log() {
            return List.copyOf(log);
        }
    }

    static final class RetrySender implements NotificationSender {
        private final NotificationSender delegate;
        private final int maxAttempts;

        RetrySender(NotificationSender delegate, int maxAttempts) {
            this.delegate = Objects.requireNonNull(delegate, "delegate");
            if (maxAttempts < 1) {
                throw new IllegalArgumentException("maxAttempts должен быть положительным");
            }
            this.maxAttempts = maxAttempts;
        }

        @Override
        public String send(String recipient, String text) {
            RuntimeException last = null;
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    return delegate.send(recipient, text);
                } catch (RuntimeException exception) {
                    last = exception;
                }
            }
            throw new IllegalStateException("Не удалось отправить после " + maxAttempts + " попыток", last);
        }
    }

    static final class MetricsSender implements NotificationSender {
        private final NotificationSender delegate;
        private int count;

        MetricsSender(NotificationSender delegate) {
            this.delegate = Objects.requireNonNull(delegate, "delegate");
        }

        @Override
        public String send(String recipient, String text) {
            count++;
            return delegate.send(recipient, text);
        }

        int count() {
            return count;
        }
    }

    static final class FlakySender implements NotificationSender {
        private int failuresLeft;

        FlakySender(int failures) {
            if (failures < 0) {
                throw new IllegalArgumentException("failures не может быть отрицательным");
            }
            this.failuresLeft = failures;
        }

        @Override
        public String send(String recipient, String text) {
            if (failuresLeft > 0) {
                failuresLeft--;
                throw new IllegalStateException("Временный сбой отправки");
            }
            return "FLAKY -> " + recipient + ": " + text;
        }
    }
}
