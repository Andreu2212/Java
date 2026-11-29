package java4.practice2;

public final class NotificationDemo {
    private NotificationDemo() {
    }

    public static void run() {
        NotificationSender email = new EmailSender();
        NotificationSender console = new ConsoleSender();

        System.out.println("Интерфейсная ссылка: " + email.send("student@example.com", "Курс открыт"));
        System.out.println("Default-метод: " + console.send("student@example.com"));

        NotificationSender interfaceRef = new EmailSender();
        EmailSender concreteRef = new EmailSender();
        System.out.println("Перегрузка через интерфейс: " + dispatch(interfaceRef, "student@example.com"));
        System.out.println("Перегрузка через конкретный тип: " + dispatch(concreteRef, "student@example.com"));

        AbstractNotificationSender abstractEmail = new AbstractEmailSender();
        AbstractNotificationSender abstractConsole = new AbstractConsoleSender();
        System.out.println(abstractEmail.send("student@example.com", "Подтверждение"));
        System.out.println(abstractConsole.send("student@example.com", "Напоминание"));

        try {
            abstractEmail.send(" ", "Текст");
        } catch (RuntimeException exception) {
            System.out.println("Шаблонный метод отклонил данные: " + exception.getMessage());
        }
    }

    static String dispatch(NotificationSender sender, String recipient) {
        return "overload(NotificationSender): " + sender.send(recipient, "Привет");
    }

    static String dispatch(EmailSender sender, String recipient) {
        return "overload(EmailSender): " + sender.send(recipient, "Привет");
    }
}
