package java4.practice1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Задание 10. Параметризованная нормализация CourseCode.
 */
class CourseCodeParameterizedTest {

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @CsvSource({
            "' java-101 ',JAVA-101",
            "JAVA-101,JAVA-101",
            "js-001,JS-001",
            "ABCD-999,ABCD-999",
            "java-101,JAVA-101"
    })
    void validCodeIsNormalized(String raw, String expected) {
        assertEquals(expected, CourseCode.normalize(raw));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" отклонён")
    @ValueSource(strings = {
            "",
            "   ",
            "JAVA-1011",
            "JAVA-10",
            "JAVA101",
            "JAVA-101!",
            "JAVA_101",
            "JAVA -101",
            "ABCDE-101",
            "A-101",
            "----",
            "JAVA-１０１"
    })
    void invalidCodeIsRejected(String raw) {
        assertThrows(IllegalArgumentException.class, () -> CourseCode.normalize(raw));
    }

    @Test
    void nullCodeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> CourseCode.normalize(null));
    }
}
