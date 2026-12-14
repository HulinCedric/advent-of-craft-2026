package com.christmastown.sleighteam;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReindeerFitnessTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 18, 0);
    private final ReindeerFitness fitness = new ReindeerFitness(Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void healthy_reindeer_can_fly() {
        assertThat(fitness.canFly(new Reindeer("Dasher", true, List.of()))).isTrue();
    }

    @Test
    void sick_reindeer_cannot_fly() {
        assertThat(fitness.canFly(new Reindeer("Comet", false, List.of()))).isFalse();
    }

    @Test
    void a_reindeer_that_flew_exactly_8_hours_can_fly() {
        assertThat(fitness.canFly(dasherFlying(flight(NOW.minusHours(10), NOW.minusHours(2))))).isTrue();
    }

    @Test
    void a_reindeer_that_flew_more_than_8_hours_must_rest() {
        assertThat(fitness.canFly(dasherFlying(flight(NOW.minusHours(11), NOW.minusHours(2))))).isFalse();
    }

    @Test
    void minutes_add_up_across_flights() {
        var longTour = flight(NOW.minusHours(12), NOW.minusHours(12).plusMinutes(470));
        var shortHop = flight(NOW.minusHours(2), NOW.minusHours(2).plusMinutes(50));

        assertThat(fitness.canFly(dasherFlying(longTour, shortHop))).isFalse();
    }

    @Test
    void only_the_part_of_a_flight_inside_the_last_24_hours_counts() {
        var lateLastNight = flight(NOW.minusHours(26), NOW.minusHours(23));
        var thisMorning = flight(NOW.minusHours(10), NOW.minusHours(10).plusMinutes(450));

        assertThat(fitness.canFly(dasherFlying(lateLastNight, thisMorning))).isFalse();
    }

    @Test
    void a_flight_that_ended_more_than_24_hours_ago_does_not_count() {
        assertThat(fitness.canFly(dasherFlying(flight(NOW.minusHours(40), NOW.minusHours(30))))).isTrue();
    }

    private static Reindeer dasherFlying(Flight... flights) {
        return new Reindeer("Dasher", true, List.of(flights));
    }

    private static Flight flight(LocalDateTime start, LocalDateTime end) {
        return new Flight(start, end);
    }
}
