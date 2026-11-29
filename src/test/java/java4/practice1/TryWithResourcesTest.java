package java4.practice1;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Задание 5. Закрытие ресурса и suppressed exceptions.
 */
class TryWithResourcesTest {

    @Test
    void resourceIsClosedOnSuccess() {
        LoggingResource resource = new LoggingResource("ok", false, false);

        try (resource) {
            resource.use();
        }

        assertEquals(List.of("open:ok", "use:ok", "close:ok"), resource.events());
    }

    @Test
    void closeFailureIsSuppressedWhenUseAlsoFails() {
        LoggingResource resource = new LoggingResource("both", true, true);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            try (resource) {
                resource.use();
            }
        });

        assertEquals("use failed: both", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length);
        assertEquals("close failed: both", exception.getSuppressed()[0].getMessage());
        assertEquals(List.of("open:both", "use:both", "close:both"), resource.events());
    }
}
