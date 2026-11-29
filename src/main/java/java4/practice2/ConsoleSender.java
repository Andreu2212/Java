package java4.practice2;

public final class ConsoleSender implements NotificationSender {
    @Override
    public String send(String recipient, String text) {
        return "CONSOLE -> " + recipient + ": " + text;
    }
}
