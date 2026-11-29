package java4.practice2;

public final class OverloadOverrideDemo {
    private OverloadOverrideDemo() {
    }

    public static void run() {
        NotificationFormatter base = new CourseNotificationFormatter();
        CourseNotificationFormatter concrete = new CourseNotificationFormatter();
        System.out.println("Через базовую ссылку: " + base.format("JAVA-101"));
        System.out.println("Через ссылку наследника: " + concrete.format("JAVA-101"));

        NotificationFormatter fixed = new FixedNotificationFormatter();
        System.out.println("После @Override: " + fixed.format("JAVA-101"));
    }

    static class NotificationFormatter {
        String format(Object payload) {
            return "object:" + payload;
        }
    }

    static final class CourseNotificationFormatter extends NotificationFormatter {
        String format(String payload) {
            return "string:" + payload;
        }
    }

    static final class FixedNotificationFormatter extends NotificationFormatter {
        @Override
        String format(Object payload) {
            return "fixed-string:" + payload;
        }
    }
}
