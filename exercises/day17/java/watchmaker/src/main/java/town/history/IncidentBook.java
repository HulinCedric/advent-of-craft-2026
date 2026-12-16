package town.history;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import town.Station;
import town.registry.StationRegistry;

public final class IncidentBook {
    private final StationRegistry registry;
    private final Map<Station, Alarm> current = new EnumMap<>(Station.class);
    private final List<Alarm> ledger = new ArrayList<>();
    private final List<Consumer<Alarm>> openings = new ArrayList<>();

    public IncidentBook(StationRegistry registry) {
        this.registry = registry;
    }

    public void onOpening(Consumer<Alarm> listener) {
        openings.add(listener);
    }

    public void report(Station station, Level level, Instant at) {
        Alarm alarm = current.get(station);
        if (alarm == null) {
            alarm = new Alarm(station, level, at);
            ledger.add(alarm);
            current.put(station, alarm);
            for (var listener : openings) listener.accept(alarm);
        } else {
            alarm.raise(level, at);
        }
    }

    public void sign(Station station, Instant at) {
        var hold = registry.profile(station).hold().orElse(Signature.STANDARD_HOLD);
        open(station).ifPresent(alarm -> alarm.sign(new Signature(at, hold)));
    }

    public void close(Station station, Instant at) {
        Optional.ofNullable(current.remove(station)).ifPresent(alarm -> alarm.close(at));
    }

    public Optional<Alarm> open(Station station) {
        return Optional.ofNullable(current.get(station));
    }

    public Collection<Alarm> open() {
        return List.copyOf(current.values());
    }

    public List<Alarm> ledger() {
        return List.copyOf(ledger);
    }
}
