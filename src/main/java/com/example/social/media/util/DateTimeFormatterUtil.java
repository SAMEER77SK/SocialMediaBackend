package com.example.social.media.util;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeFormatterUtil {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private static final DateTimeFormatter SAME_YEAR_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM");

    private static final DateTimeFormatter DIFFERENT_YEAR_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yy");

    public static String formatForFrontend(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();

        // NOW (within last 1 minute)
        if (Duration.between(dateTime, now).toMinutes() < 1) {
            return "now";
        }

        LocalDate today = now.toLocalDate();
        LocalDate inputDate = dateTime.toLocalDate();

        // TODAY
        if (inputDate.equals(today)) {
            return dateTime.format(TIME_FORMAT);
        }

        // YESTERDAY
        if (inputDate.equals(today.minusDays(1))) {
            return "yesterday";
        }

        // SAME YEAR
        if (inputDate.getYear() == today.getYear()) {
            return dateTime.format(SAME_YEAR_FORMAT);
        }

        // DIFFERENT YEAR
        return dateTime.format(DIFFERENT_YEAR_FORMAT);
    }
}


