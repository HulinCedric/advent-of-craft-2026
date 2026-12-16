package town.archive;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public record Entry(Instant at, String action, String subject) {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    static Instant stamp(LocalDate day, String time) {
        return day.atTime(LocalTime.parse(time, CLOCK)).toInstant(ZoneOffset.UTC);
    }

    static Entry parse(LocalDate day, String line) {
        String[] parts = line.strip().split("\\s+");
        if (parts.length < 2 || parts.length != (parts[1].equals("OFF") ? 2 : 3)) {
            throw new IllegalArgumentException("Expected a time, command and operand (OFF has no operand): " + line);
        }
        if (parts[1].equals("SHIFT") && !parts[2].matches("[A-Z][a-z]+")) {
            throw new IllegalArgumentException("Expected a clerk's name, e.g. Ivy");
        }
        return new Entry(stamp(day, parts[0]), parts[1], parts.length == 3 ? parts[2] : "");
    }
}
