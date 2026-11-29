package java4.practice2;

import java.util.Objects;

public abstract class AbstractNotificationSender implements NotificationSender {
    @Override
    public final String send(String recipient, String text) {
        String checkedRecipient = Objects.requireNonNull(recipient, "recipient").trim();
        String checkedText = Objects.requireNonNull(text, "text").trim();
        if (checkedRecipient.isBlank()) {
            throw new IllegalArgumentException("Получатель не может быть пустым");
        }
        if (checkedText.isBlank()) {
            throw new IllegalArgumentException("Текст уведомления не может быть пустым");
        }
        return doSend(checkedRecipient, checkedText);
    }

    protected abstract String doSend(String recipient, String text);
}

final class AbstractEmailSender extends AbstractNotificationSender {
    @Override
    protected String doSend(String recipient, String text) {
        return "ABSTRACT EMAIL -> " + recipient + ": " + text;
    }
}

final class AbstractConsoleSender extends AbstractNotificationSender {
    @Override
    protected String doSend(String recipient, String text) {
        return "ABSTRACT CONSOLE -> " + recipient + ": " + text;
    }
}
