package java4.practice6.time;

import java.time.Duration;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class WebinarSchedule {
    private WebinarSchedule() {
    }

    public static void run() {
        System.out.println("\n-- Period и Duration, DST --");
        ZoneId newYork = ZoneId.of("America/New_York");
        ZonedDateTime beforeDst = ZonedDateTime.of(2024, 3, 9, 10, 0, 0, 0, newYork);
        ZonedDateTime nextDay = beforeDst.plusDays(1);
        System.out.println("До перехода: " + beforeDst);
        System.out.println("Через Period один день: " + beforeDst.toLocalDate().plus(Period.ofDays(1)));
        System.out.println("Через Duration 24 часа: " + beforeDst.plus(Duration.ofHours(24)));
        System.out.println("Через plusDays(1): " + nextDay);
        System.out.println("Фактически прошло часов: " + Duration.between(beforeDst.toInstant(), nextDay.toInstant()).toHours());

        System.out.println("Для подписки нужен Period (календарные дни).");
        System.out.println("Для таймаута нужен Duration (точное время).");
    }
}
