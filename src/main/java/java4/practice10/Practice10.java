package java4.practice10;

public final class Practice10 {
    private Practice10() {
    }

    public static void run() {
        System.out.println("\n=== Практика 10. Callable, Future и CompletableFuture ===");

        FutureDemo.Outcome future = FutureDemo.run();
        System.out.println("\n-- Callable и Future --");
        System.out.println("Результат Runnable: " + future.runnableResult());
        System.out.println("Результат Callable: " + future.callableResult());
        System.out.println("Checked exception: " + future.checkedError());
        System.out.println("Таймаут: " + future.timeout());
        System.out.println("Отмена: " + future.cancelled());
        System.out.println("Ресурс закрыт: " + future.resourceClosed());
        System.out.println("Флаг прерывания восстановлен: " + future.interruptedFlagRestored());

        CompletableFutureDemo.PipelineReport pipeline = CompletableFutureDemo.run();
        System.out.println("\n-- Последовательное преобразование --");
        System.out.println("Executor: " + pipeline.executors());
        System.out.println("Потоки стадий: " + pipeline.loadThread() + " -> "
                + pipeline.applyThread() + " -> " + pipeline.acceptThread());
        System.out.println("Карточка: " + pipeline.card());
        System.out.println("Плоский результат: " + pipeline.flatType() + ", записей " + pipeline.enrollmentCount());

        AllOfDemo.BatchReport batch = AllOfDemo.run();
        System.out.println("\n-- allOf с сохранением результатов --");
        System.out.println("Запрошенный порядок: " + batch.requested());
        System.out.println("Загружено по порядку: " + batch.loaded());
        System.out.println("Ошибки: " + batch.errors());
        System.out.println("Fail-fast: " + batch.failFast());

        ExecutorPolicyDemo.PolicyReport policy = ExecutorPolicyDemo.run();
        System.out.println("\n-- Правильный executor --");
        System.out.println("CPU запустился во время blocking в плохой конфигурации: "
                + policy.cpuStartedDuringBlock());
        System.out.println("Раздельные executors: " + policy.separated().sizing());
        System.out.println("Поток CPU: " + policy.separated().cpuThread());
        System.out.println("Поток blocking: " + policy.separated().blockingThread());
        System.out.println("Результаты CPU: " + policy.separated().cpuResults());
        System.out.println("Результаты blocking: " + policy.separated().blockingResults());

        ThreadComparisonDemo.ComparisonReport comparison = ThreadComparisonDemo.run();
        System.out.println("\n-- Platform и virtual threads --");
        System.out.println("Platform: " + comparison.platform());
        System.out.println("Virtual: " + comparison.virtual());

        DeadlineDemo.DeadlineReport deadline = DeadlineDemo.run();
        System.out.println("\n-- Общий deadline --");
        System.out.println("Бюджет: " + deadline.budgetMillis() + " мс");
        System.out.println("Быстрая задача: " + deadline.fast());
        System.out.println("Средняя задача: " + deadline.medium());
        System.out.println("Оставшееся время до третьей задачи: " + deadline.remainingBeforeSlowMillis() + " мс");
        System.out.println("Третья задача: " + deadline.slow());
        System.out.println("Отменена: " + deadline.cancelled());
        System.out.println("Работа после отмены остановлена: " + deadline.cancelledWorkStopped());
    }
}
