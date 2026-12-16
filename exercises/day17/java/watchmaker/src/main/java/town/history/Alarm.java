package town.history;

import java.time.Instant;
import java.util.Optional;
import town.Station;

public final class Alarm {
    private final Station station;
    private final Instant openedAt;
    private Level level;
    private Instant redSince;
    private Signature signature;
    private Instant closedAt;

    Alarm(Station station, Level level, Instant openedAt) {
        this.station = station;
        this.level = level;
        this.openedAt = openedAt;
        if (level == Level.RED) redSince = openedAt;
    }

    void raise(Level incoming, Instant at) {
        if (level == Level.YELLOW && incoming == Level.RED) {
            level = Level.RED;
            redSince = at;
            signature = null;
        }
    }

    void sign(Signature signature) {
        this.signature = signature;
    }

    void close(Instant at) {
        closedAt = at;
    }

    public boolean isOpen() {
        return closedAt == null;
    }

    public boolean isSigned(Instant now) {
        return signature != null && signature.holds(now);
    }

    public boolean neverSigned() {
        return signature == null;
    }

    public Station station() { return station; }
    public Level level() { return level; }
    public Instant openedAt() { return openedAt; }
    public Optional<Instant> redSince() { return Optional.ofNullable(redSince); }
    public Optional<Signature> signature() { return Optional.ofNullable(signature); }
    public Optional<Instant> closedAt() { return Optional.ofNullable(closedAt); }
}
