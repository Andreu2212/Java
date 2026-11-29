package java4.practice6.time;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;

public final class StudyCalendar {
    private StudyCalendar() {
    }

    public static void run() {
        System.out.println("\n-- LocalDate и календарь --");
        LocalDate moduleStart = LocalDate.of(2026, 2, 2);
        LocalDate lastStudyDay = moduleStart.plusWeeks(6).minusDays(1);
        LocalDate nextModule = lastStudyDay.plus(Period.ofDays(1));
        System.out.println("Старт: " + moduleStart + ", последний день: " + lastStudyDay + ", следующий модуль: " + nextModule);
        System.out.println("Длительность: " + Period.between(moduleStart, nextModule).getDays() + " дней");
        System.out.println("2024-02-29 существует: " + LocalDate.of(2024, 2, 29));
        LocalDate immutable = moduleStart.plusDays(10);
        System.out.println("Исходная дата не изменилась: " + moduleStart + ", новая: " + immutable);
        System.out.println("Duration между датами: " + Duration.between(moduleStart.atStartOfDay(), nextModule.atStartOfDay()).toDays() + " дней");
    }
}
