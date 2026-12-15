package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReindeerSchedulerTest {

    private static Reindeer fit(String name, double speed) {
        return new Reindeer(name, speed, true);
    }

    private static Reindeer unfit(String name, double speed) {
        return new Reindeer(name, speed, false);
    }

    private static List<String> names(List<Reindeer> team) {
        return ReindeerScheduler.formation(team).stream().map(Reindeer::name).toList();
    }

    @Test
    void rudolph_leads_even_when_he_is_not_the_fastest() {
        assertEquals("Rudolph", names(List.of(fit("Comet", 44.1), fit("Rudolph", 30.0))).get(0));
    }

    @Test
    void the_others_fly_fastest_first() {
        assertEquals(List.of("Rudolph", "Comet", "Dasher", "Vixen"),
                names(List.of(fit("Vixen", 39.8), fit("Rudolph", 55.0), fit("Comet", 44.1), fit("Dasher", 42.5))));
    }

    @Test
    void unfit_reindeer_stay_in_the_stable() {
        assertEquals(List.of("Rudolph", "Dasher"),
                names(List.of(fit("Rudolph", 55.0), unfit("Comet", 44.1), fit("Dasher", 42.5))));
    }

    @Test
    void a_team_of_one_is_refused() {
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> ReindeerScheduler.formation(List.of(fit("Rudolph", 55.0))));
        assertEquals("Team size must be 2-9, got: 1", refusal.getMessage());
    }

    @Test
    void a_team_of_ten_is_refused() {
        List<Reindeer> team = new ArrayList<>(ReindeerScheduler.STANDARD_TEAM);
        team.add(fit("Olive", 38.0));
        var refusal = assertThrows(IllegalArgumentException.class, () -> ReindeerScheduler.formation(team));
        assertEquals("Team size must be 2-9, got: 10", refusal.getMessage());
    }

    @Test
    void a_team_needs_two_fit_reindeer() {
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> ReindeerScheduler.formation(List.of(fit("Rudolph", 55.0), unfit("Comet", 44.1))));
        assertEquals("Not enough fit reindeer for duty, got: 1", refusal.getMessage());
    }
}
