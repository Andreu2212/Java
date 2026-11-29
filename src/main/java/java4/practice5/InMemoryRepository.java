package java4.practice5;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryRepository<ID, T> implements Repository<ID, T> {
    private final Map<ID, T> storage = new HashMap<>();

    @Override
    public T save(ID id, T value) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(value, "value");
        if (storage.containsKey(id)) {
            throw new IllegalArgumentException("Запись с ключом уже существует: " + id);
        }
        storage.put(id, value);
        return value;
    }

    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public boolean delete(ID id) {
        Objects.requireNonNull(id, "id");
        return storage.remove(id) != null;
    }

    @Override
    public int size() {
        return storage.size();
    }
}
