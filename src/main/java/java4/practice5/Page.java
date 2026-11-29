package java4.practice5;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public record Page<T>(List<T> items, int page, int size, long total) {
    public Page {
        items = List.copyOf(Objects.requireNonNull(items, "items"));
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("page и size должны быть положительными");
        }
        if (total < items.size()) {
            throw new IllegalArgumentException("total не может быть меньше размера страницы");
        }
    }

    public static <T> Page<T> of(List<T> items, int page, int size, long total) {
        return new Page<>(items, page, size, total);
    }

    public <R> Page<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        List<R> mapped = new ArrayList<>();
        for (T item : items) {
            mapped.add(mapper.apply(item));
        }
        return new Page<>(mapped, page, size, total);
    }

    public int totalPages() {
        return (int) Math.ceil((double) total / size);
    }
}
