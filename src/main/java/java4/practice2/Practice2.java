package java4.practice2;

public final class Practice2 {
    private Practice2() {
    }

    public static void run() {
        System.out.println("\n=== Практика 2. Интерфейсы и полиморфизм ===");
        System.out.println("\n-- Форматтеры курсов --");
        FormattersDemo.run();

        System.out.println("\n-- Отправители уведомлений --");
        NotificationDemo.run();

        System.out.println("\n-- Декораторы --");
        SenderDecorators.run();

        System.out.println("\n-- Перегрузка и переопределение --");
        OverloadOverrideDemo.run();

        System.out.println("\n-- Контракты репозитория --");
        RepositoryDemo.run();

        System.out.println("\n-- Политики записи --");
        PolicyDemo.run();

        System.out.println("\n-- Конфликт default-методов --");
        DefaultMethodDemo.run();

        System.out.println("\n-- Равенство и наследование --");
        EqualityDemo.run();

        System.out.println("\n-- Sealed-результат --");
        SealedResultDemo.run();

        System.out.println("\n-- Замена строкового типа кода --");
        TypeCodeDemo.run();

        System.out.println("\n-- Композиция форматов и оплаты --");
        CompositionDemo.run();

        System.out.println("\n-- Движок правил --");
        RuleEngineDemo.run();
    }
}
