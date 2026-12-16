package town.registry;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import town.Station;

public final class Topology {
    private final Map<Station, Station> suppliers = new EnumMap<>(Station.class);

    public Topology(StationRegistry registry) {
        for (StationProfile profile : registry.all()) {
            profile.feeds().ifPresent(customer -> suppliers.put(customer, profile.station()));
        }
    }

    public Optional<Station> supplierOf(Station station) {
        return Optional.ofNullable(suppliers.get(station));
    }
}
