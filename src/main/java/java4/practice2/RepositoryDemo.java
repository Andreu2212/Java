package java4.practice2;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class RepositoryDemo {
    private RepositoryDemo() {
    }

    public static void run() {
        Course course = new Course("JAVA-201", "Коллекции", Course.Level.INTERMEDIATE, 32, new BigDecimal("9900"));

        CourseRepository broken = new ReadOnlyCourseRepository();
        try {
            broken.save(course);
        } catch (UnsupportedOperationException exception) {
            System.out.println("Нарушение LSP: " + exception.getMessage());
        }

        ReadableCourseRepository readable = new FixedWritableRepository();
        WritableCourseRepository writable = (WritableCourseRepository) readable;
        writable.save(course);
        System.out.println("Чтение через узкий контракт: " + readable.findById("JAVA-201").map(Course::shortInfo).orElse("нет"));
        System.out.println("Запись через отдельный контракт: " + writable.findById("JAVA-201").isPresent());
    }

    interface CourseRepository {
        Optional<Course> findById(String id);

        void save(Course course);
    }

    static final class ReadOnlyCourseRepository implements CourseRepository {
        @Override
        public Optional<Course> findById(String id) {
            return Optional.empty();
        }

        @Override
        public void save(Course course) {
            throw new UnsupportedOperationException("Репозиторий только для чтения");
        }
    }

    interface ReadableCourseRepository {
        Optional<Course> findById(String id);
    }

    interface WritableCourseRepository extends ReadableCourseRepository {
        void save(Course course);
    }

    static final class FixedReadOnlyRepository implements ReadableCourseRepository {
        private final Map<String, Course> storage = new HashMap<>();

        @Override
        public Optional<Course> findById(String id) {
            return Optional.ofNullable(storage.get(id));
        }
    }

    static final class FixedWritableRepository implements WritableCourseRepository {
        private final Map<String, Course> storage = new HashMap<>();

        @Override
        public Optional<Course> findById(String id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public void save(Course course) {
            Objects.requireNonNull(course, "course");
            storage.put(course.code(), course);
        }
    }
}
