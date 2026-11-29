package java4.practice6.time;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

public final class LocalDateTimeResolver {
    private LocalDateTimeResolver() {
    }

    public static ZonedDateTime resolve(LocalDateTime local, ZoneId zone) {
        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new InvalidLocalTimeException("Локальное время не существует в зоне " + zone + ": " + local);
        }
        ZoneOffset offset = offsets.getFirst();
        if (offsets.size() > 1) {
            System.out.println("Неоднозначное время " + local + ", выбран более ранний offset " + offset);
        }
        return ZonedDateTime.ofStrict(local, offset, zone);
    }

    public static void run() {
        System.out.println("\n-- LocalDateTime, Instant и зоны --");
        ZoneId newYork = ZoneId.of("America/New_York");
        LocalDateTime gap = LocalDateTime.of(2024, 3, 10, 2, 30);
        ZonedDateTime silent = gap.atZone(newYork);
        System.out.println("atZone в переход DST: " + silent + " (сдвиг на " + silent.toLocalTime() + ")");
        try {
            resolve(gap, newYork);
        } catch (InvalidLocalTimeException exception) {
            System.out.println("Строгая политика: " + exception.getMessage());
        }

        LocalDateTime overlap = LocalDateTime.of(2024, 11, 3, 1, 30);
        System.out.println("Повтор времени: " + resolve(overlap, newYork));

        Instant webinar = Instant.parse("2024-03-10T12:00:00Z");
        System.out.println("UTC: " + webinar.atZone(ZoneOffset.UTC));
        System.out.println("Москва: " + webinar.atZone(ZoneId.of("Europe/Moscow")));
        System.out.println("Токио: " + webinar.atZone(ZoneId.of("Asia/Tokyo")));
    }
}
