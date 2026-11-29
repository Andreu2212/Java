package java4.practice2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class CompositionDemo {
    private CompositionDemo() {
    }

    public static void run() {
        CourseOffering online = new CourseOffering(
                "JAVA-101",
                "Основы Java",
                new OnlineFormat("Zoom"),
                new FixedPrice(new BigDecimal("14990"))
        );
        CourseOffering classroom = new CourseOffering(
                "JAVA-201",
                "Коллекции",
                new ClassroomFormat("Ауд. 312"),
                new SubscriptionPrice(new BigDecimal("4990"), 4)
        );
        CourseOffering blended = new CourseOffering(
                "JAVA-301",
                "Продвинутая Java",
                new BlendedFormat("Ауд. 101", "Moodle"),
                new InstallmentPrice(new BigDecimal("24000"), 6)
        );

        System.out.println(online.describe() + ", итого " + online.totalPrice());
        System.out.println(classroom.describe() + ", итого " + classroom.totalPrice());
        System.out.println(blended.describe() + ", итого " + blended.totalPrice());

        CourseOffering free = new CourseOffering(
                "JAVA-000",
                "Вводный вебинар",
                new OnlineFormat("YouTube"),
                new FreePrice()
        );
        System.out.println(free.describe() + ", итого " + free.totalPrice());
    }

    record CourseOffering(String code, String title, CourseFormat format, PaymentPolicy payment) {
        CourseOffering {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(format, "format");
            Objects.requireNonNull(payment, "payment");
        }

        String describe() {
            return code + " " + title + " [" + format.description() + "]";
        }

        BigDecimal totalPrice() {
            return payment.total();
        }
    }

    interface CourseFormat {
        String description();
    }

    interface PaymentPolicy {
        BigDecimal total();
    }

    static final class OnlineFormat implements CourseFormat {
        private final String platform;

        OnlineFormat(String platform) {
            this.platform = platform;
        }

        @Override
        public String description() {
            return "онлайн, " + platform;
        }
    }

    static final class ClassroomFormat implements CourseFormat {
        private final String room;

        ClassroomFormat(String room) {
            this.room = room;
        }

        @Override
        public String description() {
            return "очно, " + room;
        }
    }

    static final class HybridFormat implements CourseFormat {
        private final String room;
        private final String platform;

        HybridFormat(String room, String platform) {
            this.room = room;
            this.platform = platform;
        }

        @Override
        public String description() {
            return "гибрид, " + room + " + " + platform;
        }
    }

    static final class BlendedFormat implements CourseFormat {
        private final String room;
        private final String platform;

        BlendedFormat(String room, String platform) {
            this.room = room;
            this.platform = platform;
        }

        @Override
        public String description() {
            return "смешанный, " + room + " + " + platform;
        }
    }

    static final class FreePrice implements PaymentPolicy {
        @Override
        public BigDecimal total() {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
    }

    static final class FixedPrice implements PaymentPolicy {
        private final BigDecimal amount;

        FixedPrice(BigDecimal amount) {
            this.amount = amount;
        }

        @Override
        public BigDecimal total() {
            return amount.setScale(2, RoundingMode.HALF_UP);
        }
    }

    static final class SubscriptionPrice implements PaymentPolicy {
        private final BigDecimal monthly;
        private final int months;

        SubscriptionPrice(BigDecimal monthly, int months) {
            this.monthly = monthly;
            this.months = months;
        }

        @Override
        public BigDecimal total() {
            return monthly.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
        }
    }

    static final class InstallmentPrice implements PaymentPolicy {
        private final BigDecimal amount;
        private final int months;

        InstallmentPrice(BigDecimal amount, int months) {
            this.amount = amount;
            this.months = months;
        }

        @Override
        public BigDecimal total() {
            BigDecimal monthly = amount.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
            return monthly.multiply(BigDecimal.valueOf(months));
        }
    }
}
