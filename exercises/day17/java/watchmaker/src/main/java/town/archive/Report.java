package town.archive;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import town.ControlRoom;
import town.Station;
import town.desk.Tile;

public record Report(String id, Station station, List<Entry> events, Instant observation) {
    public static Report parse(String line) {
        String[] fields = line.strip().split("\\s*\\|\\s*", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Expected date | station | events | observation");
        }
        LocalDate day = LocalDate.parse(fields[0]);
        var events = Arrays.stream(fields[2].split(",", -1)).map(s -> Entry.parse(day, s)).toList();
        return new Report(fields[0], Station.valueOf(fields[1]), events, Entry.stamp(day, fields[3]));
    }

    public ControlRoom run() {
        var room = new ControlRoom();
        var last = Instant.MIN;
        for (var event : events) {
            if (event.at().isBefore(last) || event.at().isAfter(observation)) {
                throw new IllegalArgumentException(id + ": check event order and observation time");
            }
            room.accept(event.at(), event.action(), event.subject());
            last = event.at();
        }
        return room;
    }

    public String replay() {
        return run().screen(observation).stream()
                .filter(tile -> tile.station() == station)
                .map(Tile::label)
                .findFirst().orElse("DARK");
    }
}
