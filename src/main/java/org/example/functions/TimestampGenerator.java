package org.example.functions;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TimestampGenerator {
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static String timeStampGenerator(String date, String time, String format) {

        try {
            if (format != null) {
                format = ":" + format;
            }
            String dateTime = date + " " + time;
            LocalDateTime localDateTime = LocalDateTime.parse(dateTime, dateFormat);
            Instant instant = localDateTime.atZone(ZoneId.of("Europe/Berlin")).toInstant();
            long seconds = instant.getEpochSecond();
            if (format == null) {

                return "<t:" + seconds + ">";
            } else {
                return "<t:" + seconds + format + ">";
            }

        } catch (
                DateTimeParseException e) {
            return "no valid Timestamp entered ";
        }
    }
}
