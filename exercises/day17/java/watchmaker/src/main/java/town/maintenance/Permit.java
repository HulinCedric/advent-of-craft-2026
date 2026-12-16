package town.maintenance;

import java.time.Instant;
import town.Station;

public record Permit(Station station, Instant issued, Instant expires) {
    boolean valid(Instant at) {
        return at.isBefore(expires);
    }
}
