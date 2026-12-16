package town.history;

import java.time.Duration;
import java.time.Instant;

public final class Escalation {
    private final Duration patience;

    public Escalation(Duration patience) {
        this.patience = patience;
    }

    public boolean due(Alarm alarm, Instant now) {
        if (alarm.level() != Level.RED || !alarm.neverSigned()) return false;
        return alarm.redSince().map(since -> now.isAfter(since.plus(patience))).orElse(false);
    }
}
