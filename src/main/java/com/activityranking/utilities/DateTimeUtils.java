package com.activityranking.utilities;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;

public final class DateTimeUtils {

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT);

    private DateTimeUtils() {
    }

    // Date parsing: Accept ISO dates and the assumed English format.
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            return LocalDate.parse(text.strip(), DISPLAY_DATE);
        }
    }

    // Time zone: Resolve today's date in the selected city's zone.
    public static LocalDate today(String timeZone) {
        return LocalDate.now(ZoneId.of(timeZone));
    }

    // Date continuity: Require one-day increments to reject duplicates and gaps.
    public static boolean isConsecutive(List<LocalDate> dates) {
        if (dates.isEmpty()) {
            return false;
        }
        for (int i = 1; i < dates.size(); i++) {
            if (!dates.get(i).equals(dates.get(i - 1).plusDays(1))) {
                return false;
            }
        }
        return true;
    }
}
