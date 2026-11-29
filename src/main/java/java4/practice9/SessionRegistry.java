package java4.practice9;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionRegistry {
    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();

    public Session create(String token, String studentId) {
        return sessions.computeIfAbsent(token, key -> new Session(key, studentId));
    }

    public Optional<Session> find(String token) {
        return Optional.ofNullable(sessions.get(token));
    }

    public boolean remove(String token) {
        return sessions.remove(token) != null;
    }

    public int size() {
        return sessions.size();
    }

    public record Session(String token, String studentId) {
    }
}
