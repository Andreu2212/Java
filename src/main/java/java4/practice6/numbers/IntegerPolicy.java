package java4.practice6.numbers;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class IntegerPolicy {
    private IntegerPolicy() {
    }

    public static void run() {
        System.out.println("\n-- Integer и unboxing --");
        Integer smallFirst = 100;
        Integer smallSecond = 100;
        Integer largeFirst = 1000;
        Integer largeSecond = 1000;
        System.out.println("100 == 100: " + (smallFirst == smallSecond));
        System.out.println("1000 == 1000: " + (largeFirst == largeSecond));
        System.out.println("1000 equals 1000: " + largeFirst.equals(largeSecond));
        System.out.println("Objects.equals(null, 1000): " + Objects.equals(null, largeFirst));

        Integer missing = null;
        try {
            int value = missing;
            System.out.println(value);
        } catch (NullPointerException exception) {
            System.out.println("Присваивание null в int: NullPointerException");
        }

        Map<String, Integer> counts = new HashMap<>();
        counts.put("JAVA-101", 1);
        Integer count = counts.get("JAVA-999");
        int safe = count == null ? 0 : count;
        System.out.println("Безопасное значение счётчика: " + safe);
        System.out.println("Сравнение через equals: " + Integer.valueOf(1000).equals(Integer.valueOf(1000)));
    }
}
