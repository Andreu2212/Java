package java4.practice6;

import java4.practice6.domain.CourseOffering;
import java4.practice6.domain.CourseTitle;
import java4.practice6.domain.EarlyBirdPolicy;
import java4.practice6.domain.Money;
import java4.practice6.domain.PricingService;
import java4.practice6.domain.Purchase;
import java4.practice6.domain.RefundService;
import java4.practice6.domain.WebinarSeriesPlan;
import java4.practice6.numbers.DecimalDemo;
import java4.practice6.numbers.DiscountAllocator;
import java4.practice6.numbers.IntegerPolicy;
import java4.practice6.numbers.RandomSampleService;
import java4.practice6.strings.CourseCode;
import java4.practice6.strings.ReportBuilder;
import java4.practice6.strings.StringIdentityDemo;
import java4.practice6.time.DateParser;
import java4.practice6.time.LocalDateTimeResolver;
import java4.practice6.time.StudyCalendar;
import java4.practice6.time.WebinarSchedule;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Currency;
import java.util.List;

public final class Practice6 {
    private Practice6() {
    }

    public static void run() {
        System.out.println("\n=== Практика 6. Стандартная библиотека Java ===");
        StringIdentityDemo.run();
        ReportBuilder.run();
        CourseCode.run();
        IntegerPolicy.run();
        DecimalDemo.run();
        DiscountAllocator.run();
        RandomSampleService.run();
        StudyCalendar.run();
        WebinarSchedule.run();
        DateParser.run();
        LocalDateTimeResolver.run();
        domainDemo();
    }

    private static void domainDemo() {
        System.out.println("\n-- Доменные классы --");
        CourseTitle first = CourseTitle.of("  Java   Collections  ");
        CourseTitle second = CourseTitle.of("java collections");
        System.out.println("Отображение: " + first.display() + ", ключ: " + first.searchKey());
        System.out.println("Одинаковый ключ: " + first.searchKey().equals(second.searchKey()));

        Money base = Money.rub(new BigDecimal("20000.00"));
        Money same = Money.rub(new BigDecimal("20000.0"));
        System.out.println("Money equals по compareTo: " + base.equals(same));
        try {
            base.add(new Money(BigDecimal.TEN, Currency.getInstance("USD")));
        } catch (RuntimeException exception) {
            System.out.println("Разные валюты: " + exception.getMessage());
        }

        ZoneId newYork = ZoneId.of("America/New_York");
        Instant start = Instant.parse("2026-11-15T15:00:00Z");
        Instant end = Instant.parse("2027-01-15T15:00:00Z");
        CourseOffering offering = new CourseOffering(
                "JAVA-601",
                "Надёжная Java",
                base,
                newYork,
                start,
                end,
                12
        );
        System.out.println("Старт у организатора: " + offering.startInOrganizerZone());
        System.out.println("Конец у организатора: " + offering.endInOrganizerZone());

        EarlyBirdPolicy earlyBird = new EarlyBirdPolicy(Instant.parse("2026-11-01T00:00:00Z"), new BigDecimal("15"));
        PricingService pricing = new PricingService();
        Money earlyPrice = pricing.priceFor(offering, Instant.parse("2026-10-20T12:00:00Z"), earlyBird);
        Money regularPrice = pricing.priceFor(offering, start, earlyBird);
        System.out.println("Early bird: " + earlyPrice + ", обычная: " + regularPrice);

        Purchase purchase = new Purchase("s-1", offering, earlyPrice, Instant.parse("2026-10-20T12:00:00Z"));
        RefundService refunds = new RefundService();
        System.out.println("Возврат до старта: " + refunds.refund(purchase, Instant.parse("2026-11-01T00:00:00Z")));
        System.out.println("Возврат в середине: " + refunds.refund(purchase, start.plus(Duration.ofDays(30))));
        System.out.println("Возврат после конца: " + refunds.refund(purchase, end.plus(Duration.ofDays(1))));

        WebinarSeriesPlan series = new WebinarSeriesPlan(
                "Java Q&A",
                java.time.LocalTime.of(10, 0),
                newYork,
                java.time.LocalDate.of(2024, 3, 3),
                4
        );
        System.out.println("Серия в зоне организатора: " + series.occurrences());
        System.out.println("Серия для зрителя Москвы: " + series.occurrencesFor(ZoneId.of("Europe/Moscow")));
        System.out.println("Сдвиг из-за DST виден в разнице местного времени.");
    }
}
