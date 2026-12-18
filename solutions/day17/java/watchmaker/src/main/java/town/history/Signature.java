package town.history;

import java.time.Duration;
import java.time.Instant;

public record Signature(Instant at, Duration hold) {
    public static final Duration STANDARD_HOLD = Duration.ofMinutes(15);

    public Instant until() {
        return at.plus(hold);
    }

    boolean holds(Instant now) {
        return !now.isAfter(until());
    }
}
