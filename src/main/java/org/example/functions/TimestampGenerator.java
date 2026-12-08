package org.example.functions;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TimestampGenerator {
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static String timeStampGenerator(String date, String time) {
        String dateTime = date + " " + time;
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(dateTime, dateFormat);
            Instant instant = localDateTime.atZone(ZoneId.of("Europe/Berlin")).toInstant();
            long seconds = instant.getEpochSecond();

            return "<t:" + seconds + ":F>";

        } catch (
                DateTimeParseException e) {
            return "the Timestamp{"+dateTime+"} you entered is invalid";
        }
    }
}
