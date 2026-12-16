package town.intake;

import java.time.Instant;
import java.util.Optional;
import town.registry.StationRegistry;

public final class WireDecoder {
    private final StationRegistry registry;

    public WireDecoder(StationRegistry registry) {
        this.registry = registry;
    }

    public Optional<Signal> decode(Instant at, String wire) {
        String[] parts = wire.strip().split("[-/ ]");
        if (parts.length != 2) return Optional.empty();
        var kind = switch (parts[1]) {
            case "W" -> Signal.Kind.WATCH;
            case "T" -> Signal.Kind.TRIP;
            case "C" -> Signal.Kind.CLEAR;
            default -> null;
        };
        if (kind == null) return Optional.empty();
        return registry.byCode(parts[0]).map(station -> new Signal(at, station, kind));
    }
}
