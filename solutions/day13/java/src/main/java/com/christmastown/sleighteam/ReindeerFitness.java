package com.christmastown.sleighteam;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

public class ReindeerFitness {
    private static final Duration MAX_FLIGHT_TIME = Duration.ofHours(8);
    private static final Duration REST_WINDOW = Duration.ofHours(24);

    private final Clock clock;

    public ReindeerFitness(Clock clock) {
        this.clock = clock;
    }

    public boolean canFly(Reindeer reindeer) {
        return reindeer.healthy() && !needsRest(reindeer);
    }

    private boolean needsRest(Reindeer reindeer) {
        return flightTimeInRestWindow(reindeer).compareTo(MAX_FLIGHT_TIME) > 0;
    }

    private Duration flightTimeInRestWindow(Reindeer reindeer) {
        var now = LocalDateTime.now(clock);
        var windowStart = now.minus(REST_WINDOW);
        return reindeer.flights().stream()
                .map(flight -> flight.timeWithin(windowStart, now))
                .reduce(Duration.ZERO, Duration::plus);
    }
}
