package town.maintenance;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import town.Station;

public final class PermitOffice {
    private final Duration length;
    private final Map<Station, Permit> permits = new EnumMap<>(Station.class);

    public PermitOffice(Duration length) {
        this.length = length;
    }

    public void issue(Station station, Instant at) {
        permits.put(station, new Permit(station, at, at.plus(length)));
    }

    public void withdraw(Station station) {
        permits.remove(station);
    }

    public boolean covers(Station station, Instant at) {
        var permit = permits.get(station);
        return permit != null && permit.valid(at);
    }
}
