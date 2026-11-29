package java4.practice2;

public interface NotificationSender {
    String send(String recipient, String text);

    default String send(String recipient) {
        return send(recipient, "Стандартное уведомление");
    }
}
