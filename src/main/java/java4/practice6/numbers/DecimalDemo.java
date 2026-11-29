package java4.practice6.numbers;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DecimalDemo {
    private DecimalDemo() {
    }

    public static void run() {
        System.out.println("\n-- BigDecimal --");
        BigDecimal fromDouble = new BigDecimal(0.1);
        BigDecimal valueOf = BigDecimal.valueOf(0.1);
        BigDecimal fromString = new BigDecimal("0.1");
        System.out.println("new BigDecimal(0.1): " + fromDouble);
        System.out.println("BigDecimal.valueOf(0.1): " + valueOf);
        System.out.println("new BigDecimal(\"0.1\"): " + fromString);

        BigDecimal coursePrice = new BigDecimal("14990.00");
        BigDecimal total = coursePrice.multiply(BigDecimal.valueOf(3));
        System.out.println("Три курса: " + total);
        System.out.println("Скидка 10%: " + coursePrice.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP));
        System.out.println("Деление 10/3: " + BigDecimal.TEN.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP));
    }
}
