package java4.practice1;

import java.util.List;

/**
 * Задание 2. Классификация десяти типовых ситуаций отказа.
 */
public final class ExceptionClassification {

    private ExceptionClassification() {
    }

    public enum Policy {
        CHECKED,
        UNCHECKED,
        RESULT,
        UNRECOVERABLE
    }

    public record Situation(String name, Policy policy, String explanation) {
    }

    public static List<Situation> situations() {
        return List.of(
                new Situation("Неверный аргумент метода", Policy.UNCHECKED,
                        "IllegalArgumentException: ошибка вызывающего кода, исправляется программистом"),
                new Situation("Отсутствующий файл", Policy.CHECKED,
                        "IOException: внешний ресурс может появиться; вызывающий выбирает файл или создаёт его"),
                new Situation("Нарушение состояния", Policy.UNCHECKED,
                        "IllegalStateException: вызывающий нарушил порядок операций"),
                new Situation("Сетевой отказ", Policy.CHECKED,
                        "IOException: временная инфраструктурная ошибка, возможен retry"),
                new Situation("Ошибка конфигурации", Policy.CHECKED,
                        "Ошибка старта: приложение не может работать, но это не Error"),
                new Situation("Недостаток памяти", Policy.UNRECOVERABLE,
                        "OutOfMemoryError: восстановление не гарантировано, процесс нужно завершать"),
                new Situation("Ошибка формата числа", Policy.UNCHECKED,
                        "NumberFormatException: входные данные должны валидироваться до разбора"),
                new Situation("Ошибка БД / constraint", Policy.CHECKED,
                        "SQLException: инфраструктурный сбой, транзакция откатывается"),
                new Situation("Пользователь отменил операцию", Policy.RESULT,
                        "CANCELLED в типизированном результате: это не ошибка программы"),
                new Situation("Конкурентное изменение", Policy.UNCHECKED,
                        "ConcurrentModificationException: дефект алгоритма обхода коллекции")
        );
    }

    static void run() {
        DemoOutput.section("Задание 2. Checked или unchecked");
        System.out.printf("%-34s %-14s %s%n", "Ситуация", "Политика", "Обоснование");
        for (Situation situation : situations()) {
            System.out.printf("%-34s %-14s %s%n",
                    situation.name(), situation.policy(), situation.explanation());
        }
    }
}
