package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultSleighPositionAssignerTest {

    private final DefaultSleighPositionAssigner assigner = new DefaultSleighPositionAssigner();

    private static Reindeer reindeer(String name, double speed) {
        return new ReindeerImpl("R-" + name, name, speed, false, true);
    }

    private static Reindeer rudolph(double speed) {
        return new ReindeerImpl("R-Rudolph", "Rudolph", speed, true, true);
    }

    private static Reindeer unfit(String name, double speed) {
        return new ReindeerImpl("R-" + name, name, speed, false, false);
    }

    private static List<String> names(List<Reindeer> formation) {
        return formation.stream().map(Reindeer::getName).toList();
    }

    @Test
    void shouldAssignRudolphToPositionZero() {
        List<Reindeer> formation = assigner.assignPositions(List.of(reindeer("Comet", 44.1), rudolph(30.0)));
        assertEquals("Rudolph", formation.get(0).getName());
    }

    @Test
    void shouldAssignFastestReindeerFirst() {
        List<Reindeer> formation = assigner.assignPositions(
                List.of(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)));
        assertEquals(List.of("Rudolph", "Comet", "Dasher", "Vixen"), names(formation));
    }

    @Test
    void shouldFilterOutUnfitReindeer() {
        List<Reindeer> formation = assigner.assignPositions(
                List.of(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)));
        assertEquals(List.of("Rudolph", "Dasher"), names(formation));
    }

    @Test
    void shouldThrowSleighCapacityExceptionForTeamOfOne() {
        assertThrows(SleighCapacityException.class, () -> assigner.assignPositions(List.of(rudolph(55.0))));
    }

    @Test
    void shouldThrowSleighCapacityExceptionForNullList() {
        assertThrows(SleighCapacityException.class, () -> assigner.assignPositions(null));
    }

    @Test
    void shouldThrowSleighCapacityExceptionWhenNotEnoughFitReindeer() {
        assertThrows(SleighCapacityException.class,
                () -> assigner.assignPositions(List.of(rudolph(55.0), unfit("Comet", 44.1))));
    }

    @Test
    void shouldReturnUnmodifiableFormation() {
        List<Reindeer> formation = assigner.assignPositions(List.of(rudolph(55.0), reindeer("Comet", 44.1)));
        assertThrows(UnsupportedOperationException.class, () -> formation.add(reindeer("Dasher", 42.5)));
    }

    @Test
    void shouldUseInjectedSpeedCalculator() {
        DefaultSleighPositionAssigner slowestFirst = new DefaultSleighPositionAssigner(r -> -r.getSpeedRating());
        List<Reindeer> formation = slowestFirst.assignPositions(
                List.of(rudolph(55.0), reindeer("Comet", 44.1), reindeer("Vixen", 39.8)));
        assertEquals(List.of("Rudolph", "Vixen", "Comet"), names(formation));
    }

    @Test
    void shouldRejectNullSpeedCalculator() {
        assertThrows(IllegalArgumentException.class, () -> new DefaultSleighPositionAssigner(null));
    }
}
