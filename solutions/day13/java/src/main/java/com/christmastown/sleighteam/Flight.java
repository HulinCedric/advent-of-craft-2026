package com.christmastown.sleighteam;

import java.time.Duration;
import java.time.LocalDateTime;

public record Flight(LocalDateTime start, LocalDateTime end) {

    public Duration timeWithin(LocalDateTime from, LocalDateTime to) {
        var overlapStart = start.isAfter(from) ? start : from;
        var overlapEnd = end.isBefore(to) ? end : to;
        return overlapEnd.isAfter(overlapStart) ? Duration.between(overlapStart, overlapEnd) : Duration.ZERO;
    }
}
