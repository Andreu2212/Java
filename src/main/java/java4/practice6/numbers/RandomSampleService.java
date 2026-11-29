package java4.practice6.numbers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.random.RandomGenerator;

public final class RandomSampleService {
    private RandomSampleService() {
    }

    public static List<Integer> sample(int count, int minInclusive, int maxInclusive, long seed) {
        if (count < 0) {
            throw new IllegalArgumentException("count не может быть отрицательным");
        }
        if (minInclusive > maxInclusive) {
            throw new IllegalArgumentException("min больше max");
        }
        RandomGenerator generator = new java.util.Random(seed);
        List<Integer> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(generator.nextInt(minInclusive, maxInclusive + 1));
        }
        return List.copyOf(result);
    }

    public static Stats stats(List<Integer> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Нет значений");
        }
        IntSummaryStatistics summary = values.stream().mapToInt(Integer::intValue).summaryStatistics();
        BigDecimal average = BigDecimal.valueOf(summary.getSum())
                .divide(BigDecimal.valueOf(summary.getCount()), 2, RoundingMode.HALF_UP);
        return new Stats(summary.getMin(), summary.getMax(), average);
    }

    public record Stats(int min, int max, BigDecimal average) {
    }

    public static void run() {
        System.out.println("\n-- Случайные числа --");
        List<Integer> sample = sample(10, 1, 6, 42);
        System.out.println("Выборка с seed 42: " + sample);
        System.out.println("Повтор с тем же seed: " + sample(10, 1, 6, 42).equals(sample));
        System.out.println("Статистика: " + stats(sample));
        System.out.println("Производственный источник без seed: " + new java.util.Random().nextInt(1, 7));
    }
}
