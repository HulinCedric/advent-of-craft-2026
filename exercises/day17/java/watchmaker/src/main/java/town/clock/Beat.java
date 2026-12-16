package town.clock;

import java.time.Duration;
import java.time.Instant;

public record Beat(Duration period) {
    public Beat {
        if (period.isNegative() || period.isZero() || period.toSeconds() * 1000 != period.toMillis()) {
            throw new IllegalArgumentException("The beat must be a whole number of seconds: " + period);
        }
    }

    public Instant atOrBefore(Instant at) {
        long seconds = at.getEpochSecond();
        return Instant.ofEpochSecond(seconds - Math.floorMod(seconds, period.toSeconds()));
    }

    public Instant before(Instant at) {
        Instant mark = atOrBefore(at);
        return mark.equals(at) ? mark.minus(period) : mark;
    }
}
