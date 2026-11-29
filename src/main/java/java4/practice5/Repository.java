package java4.practice5;

import java.util.List;
import java.util.Optional;

public interface Repository<ID, T> {
    T save(ID id, T value);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean delete(ID id);

    int size();
}
