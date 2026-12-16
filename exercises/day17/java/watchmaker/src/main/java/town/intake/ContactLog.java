package town.intake;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import town.Station;
import town.registry.StationRegistry;

final class ContactLog {
    private final StationRegistry registry;
    private final Map<Station, Instant> readings = new EnumMap<>(Station.class);

    ContactLog(StationRegistry registry) {
        this.registry = registry;
    }

    boolean record(Signal signal) {
        Instant first = readings.put(signal.station(), signal.at());
        var window = registry.profile(signal.station()).intake();
        if (first == null || signal.at().isAfter(first.plus(window))) {
            return false;
        }
        reset(signal.station());
        return true;
    }

    void reset(Station station) {
        readings.remove(station);
    }
}
