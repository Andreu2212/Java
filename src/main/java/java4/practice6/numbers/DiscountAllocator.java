package java4.practice6.numbers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DiscountAllocator {
    private DiscountAllocator() {
    }

    public static List<BigDecimal> allocate(BigDecimal discount, List<BigDecimal> prices) {
        if (discount.signum() < 0) {
            throw new IllegalArgumentException("Скидка не может быть отрицательной");
        }
        BigDecimal total = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (discount.compareTo(total) > 0) {
            throw new IllegalArgumentException("Скидка больше суммы");
        }
        if (prices.isEmpty()) {
            return List.of();
        }

        List<BigDecimal> floors = new ArrayList<>();
        List<BigDecimal> fractions = new ArrayList<>();
        BigDecimal allocated = BigDecimal.ZERO;
        for (BigDecimal price : prices) {
            BigDecimal raw = discount.multiply(price).divide(total, 10, RoundingMode.HALF_UP);
            BigDecimal floor = raw.setScale(2, RoundingMode.DOWN);
            floors.add(floor);
            fractions.add(raw.subtract(floor));
            allocated = allocated.add(floor);
        }

        BigDecimal remaining = discount.setScale(2, RoundingMode.HALF_UP).subtract(allocated);
        int cents = remaining.movePointRight(2).intValueExact();
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < prices.size(); i++) {
            order.add(i);
        }
        order.sort(Comparator.<Integer, BigDecimal>comparing(fractions::get).reversed().thenComparingInt(i -> i));
        for (int i = 0; i < cents; i++) {
            int index = order.get(i % order.size());
            floors.set(index, floors.get(index).add(new BigDecimal("0.01")));
        }
        return List.copyOf(floors);
    }

    public static void run() {
        System.out.println("\n-- Распределение скидки --");
        List<BigDecimal> prices = List.of(
                new BigDecimal("1000.00"),
                new BigDecimal("2000.00"),
                new BigDecimal("3000.00")
        );
        BigDecimal discount = new BigDecimal("100.00");
        List<BigDecimal> allocation = allocate(discount, prices);
        BigDecimal sum = allocation.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Цены: " + prices);
        System.out.println("Скидка: " + discount + ", распределение: " + allocation + ", сумма: " + sum);
        System.out.println("Остаток не потерян: " + (sum.compareTo(discount) == 0));
    }
}
