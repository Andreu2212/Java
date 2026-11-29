package java4.practice2;

public final class EmailSender implements NotificationSender {
    @Override
    public String send(String recipient, String text) {
        return "EMAIL -> " + recipient + ": " + text;
    }
}
