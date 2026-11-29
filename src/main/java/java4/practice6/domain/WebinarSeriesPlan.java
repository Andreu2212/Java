package java4.practice6.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record WebinarSeriesPlan(
        String title,
        LocalTime localTime,
        ZoneId organizerZone,
        LocalDate firstDate,
        int weeks
) {
    public WebinarSeriesPlan {
        title = Objects.requireNonNull(title, "title").trim();
        Objects.requireNonNull(localTime, "localTime");
        Objects.requireNonNull(organizerZone, "organizerZone");
        Objects.requireNonNull(firstDate, "firstDate");
        if (weeks < 1) {
            throw new IllegalArgumentException("Количество недель должно быть положительным");
        }
    }

    public List<ZonedDateTime> occurrences() {
        List<ZonedDateTime> result = new ArrayList<>();
        for (int week = 0; week < weeks; week++) {
            result.add(ZonedDateTime.of(firstDate.plusWeeks(week), localTime, organizerZone));
        }
        return List.copyOf(result);
    }

    public List<ZonedDateTime> occurrencesFor(ZoneId viewerZone) {
        return occurrences().stream().map(occurrence -> occurrence.withZoneSameInstant(viewerZone)).toList();
    }
}
