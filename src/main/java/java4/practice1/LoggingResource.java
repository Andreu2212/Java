package java4.practice1;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Тестовый ресурс, который логирует open / use / close и умеет падать в use
 * или close. Используется для демонстрации try-with-resources и suppressed
 * exceptions.
 */
public final class LoggingResource implements AutoCloseable {

    private final String name;
    private final boolean failOnUse;
    private final boolean failOnClose;
    private final List<String> events = new ArrayList<>();
    private boolean closed;

    public LoggingResource(String name, boolean failOnUse, boolean failOnClose) {
        this.name = Objects.requireNonNull(name, "name");
        this.failOnUse = failOnUse;
        this.failOnClose = failOnClose;
        events.add("open:" + name);
    }

    public void use() {
        if (closed) {
            throw new IllegalStateException("resource already closed: " + name);
        }
        events.add("use:" + name);
        if (failOnUse) {
            throw new IllegalStateException("use failed: " + name);
        }
    }

    @Override
    public void close() {
        if (closed) {
            events.add("close-again:" + name);
            return;
        }
        closed = true;
        events.add("close:" + name);
        if (failOnClose) {
            throw new IllegalStateException("close failed: " + name);
        }
    }

    public List<String> events() {
        return List.copyOf(events);
    }
}
