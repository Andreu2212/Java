package java4.practice2;

import java.util.EnumMap;
import java.util.Map;

public final class TypeCodeDemo {
    private TypeCodeDemo() {
    }

    public static void run() {
        NotificationService service = new NotificationService(Map.of(
                NotificationChannel.EMAIL, new EmailStrategy(),
                NotificationChannel.SMS, new SmsStrategy(),
                NotificationChannel.PUSH, new PushStrategy()
        ));
        System.out.println(service.notify(NotificationChannel.EMAIL, "student@example.com", "Курс открыт"));
        System.out.println(service.notify(NotificationChannel.SMS, "+79990000000", "Курс открыт"));
        System.out.println(service.notify(NotificationChannel.PUSH, "device-42", "Курс открыт"));

        NotificationService extended = new NotificationService(new EnumMap<>(Map.of(
                NotificationChannel.EMAIL, new EmailStrategy(),
                NotificationChannel.SMS, new SmsStrategy(),
                NotificationChannel.PUSH, new PushStrategy()
        )));
        extended.register(NotificationChannel.TELEGRAM, new TelegramStrategy());
        System.out.println(extended.notify(NotificationChannel.TELEGRAM, "@student", "Курс открыт"));
    }

    enum NotificationChannel {
        EMAIL,
        SMS,
        PUSH,
        TELEGRAM
    }

    interface NotificationStrategy {
        String build(String recipient, String text);
    }

    static final class EmailStrategy implements NotificationStrategy {
        @Override
        public String build(String recipient, String text) {
            return "EMAIL " + recipient + ": " + text;
        }
    }

    static final class SmsStrategy implements NotificationStrategy {
        @Override
        public String build(String recipient, String text) {
            return "SMS " + recipient + ": " + text;
        }
    }

    static final class PushStrategy implements NotificationStrategy {
        @Override
        public String build(String recipient, String text) {
            return "PUSH " + recipient + ": " + text;
        }
    }

    static final class TelegramStrategy implements NotificationStrategy {
        @Override
        public String build(String recipient, String text) {
            return "TELEGRAM " + recipient + ": " + text;
        }
    }

    static final class NotificationService {
        private final Map<NotificationChannel, NotificationStrategy> strategies;

        NotificationService(Map<NotificationChannel, NotificationStrategy> strategies) {
            this.strategies = new EnumMap<>(strategies);
        }

        void register(NotificationChannel channel, NotificationStrategy strategy) {
            strategies.put(channel, strategy);
        }

        String notify(NotificationChannel channel, String recipient, String text) {
            NotificationStrategy strategy = strategies.get(channel);
            if (strategy == null) {
                throw new IllegalArgumentException("Нет стратегии для канала " + channel);
            }
            return strategy.build(recipient, text);
        }
    }
}
