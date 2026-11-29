package java4.practice3;

import java4.practice2.NotificationSender;

import java.util.Objects;

public final class RateLimitedSender implements NotificationSender {
    private final NotificationSender delegate;
    private final int limit;
    private int sent;

    public RateLimitedSender(NotificationSender delegate, int limit) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        if (limit < 1) {
            throw new IllegalArgumentException("limit должен быть положительным");
        }
        this.limit = limit;
    }

    @Override
    public String send(String recipient, String text) {
        if (sent >= limit) {
            throw new IllegalStateException("Превышен лимит отправок: " + limit);
        }
        sent++;
        return delegate.send(recipient, text);
    }

    public int sent() {
        return sent;
    }
}
