package com.christmastown.scheduling;

import java.util.Comparator;
import java.util.List;

public final class ReindeerScheduler {

    static final List<Reindeer> STANDARD_TEAM = List.of(
            new Reindeer("Rudolph", 55.0, true),
            new Reindeer("Comet", 44.1, true),
            new Reindeer("Prancer", 43.2, true),
            new Reindeer("Dasher", 42.5, true),
            new Reindeer("Donner", 42.0, true),
            new Reindeer("Blitzen", 41.7, true),
            new Reindeer("Dancer", 41.0, true),
            new Reindeer("Cupid", 40.5, true),
            new Reindeer("Vixen", 39.8, true));

    private static final Comparator<Reindeer> RUDOLPH_THEN_FASTEST =
            Comparator.comparing((Reindeer r) -> !r.name().equals("Rudolph"))
                    .thenComparing(Comparator.comparingDouble(Reindeer::speed).reversed());

    private ReindeerScheduler() {
    }

    public static List<Reindeer> formation(List<Reindeer> team) {
        if (team == null || team.size() < 2 || team.size() > 9) {
            throw new IllegalArgumentException("Team size must be 2-9, got: " + (team == null ? 0 : team.size()));
        }
        List<Reindeer> formation = team.stream()
                .filter(Reindeer::fitForDuty)
                .sorted(RUDOLPH_THEN_FASTEST)
                .toList();
        if (formation.size() < 2) {
            throw new IllegalArgumentException("Not enough fit reindeer for duty, got: " + formation.size());
        }
        return formation;
    }
}
