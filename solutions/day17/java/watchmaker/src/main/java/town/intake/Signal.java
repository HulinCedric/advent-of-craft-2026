package town.intake;

import java.time.Instant;
import town.Station;

public record Signal(Instant at, Station station, Kind kind) {
    public enum Kind { WATCH, TRIP, CLEAR }
}
