package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReindeerSchedulerServiceTest {

    private final List<SchedulingEvent> events = new ArrayList<>();

    private ReindeerSchedulerService service() {
        SchedulingEventPublisher publisher = new SchedulingEventPublisher();
        publisher.registerListener(events::add);
        return new ReindeerSchedulerService(new DefaultSleighPositionAssigner(), publisher);
    }

    private static Reindeer reindeer(String name, double speed) {
        return ReindeerBuilder.aReindeer().withIdentifier("R-" + name).withName(name).withSpeedRating(speed).build();
    }

    private static Reindeer rudolph(double speed) {
        return ReindeerBuilder.aReindeer().withIdentifier("R-Rudolph").withName("Rudolph")
                .withSpeedRating(speed).asLeadReindeer().build();
    }

    private static Reindeer unfit(String name, double speed) {
        return ReindeerBuilder.aReindeer().withIdentifier("R-" + name).withName(name)
                .withSpeedRating(speed).unfitForDuty().build();
    }

    private static List<String> names(SchedulingResult result) {
        return result.getFormation().stream().map(Reindeer::getName).toList();
    }

    @Test
    void shouldPlaceRudolphInLeadEvenWhenHeIsNotTheFastest() {
        SchedulingResult result = service().scheduleTeam(List.of(reindeer("Comet", 44.1), rudolph(30.0)));
        assertEquals("Rudolph", names(result).get(0));
    }

    @Test
    void shouldPlaceTheOthersFastestFirst() {
        SchedulingResult result = service().scheduleTeam(
                List.of(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)));
        assertEquals(List.of("Rudolph", "Comet", "Dasher", "Vixen"), names(result));
    }

    @Test
    void shouldLeaveUnfitReindeerOutOfTheFormation() {
        SchedulingResult result = service().scheduleTeam(
                List.of(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)));
        assertEquals(List.of("Rudolph", "Dasher"), names(result));
    }

    @Test
    void shouldRefuseATeamOfOne() {
        SchedulingResult result = service().scheduleTeam(List.of(rudolph(55.0)));
        assertFalse(result.isSuccess());
    }

    @Test
    void shouldRefuseATeamOfTen() {
        List<Reindeer> team = new ArrayList<>(ReindeerFactory.createStandardTeam());
        team.add(reindeer("Olive", 38.0));
        assertFalse(service().scheduleTeam(team).isSuccess());
    }

    @Test
    void shouldRefuseATeamWithFewerThanTwoFitReindeer() {
        SchedulingResult result = service().scheduleTeam(List.of(rudolph(55.0), unfit("Comet", 44.1)));
        assertFalse(result.isSuccess());
    }

    @Test
    void shouldScheduleStandardTeamSuccessfully() {
        assertTrue(service().scheduleStandardTeam().isSuccess());
    }

    @Test
    void shouldScheduleStandardTeamOfNine() {
        assertEquals(9, service().scheduleStandardTeam().getFormation().size());
    }

    @Test
    void shouldReturnErrorMessageWhenTeamIsTooSmall() {
        SchedulingResult result = service().scheduleTeam(List.of(rudolph(55.0)));
        assertEquals("Team size must be between 2 and 9, got: 1", result.getErrorMessage());
    }

    @Test
    void shouldPublishSuccessEventWhenSchedulingSucceeds() {
        service().scheduleStandardTeam();
        assertEquals(SchedulingEvent.EventType.SUCCESS, events.get(0).getType());
    }

    @Test
    void shouldPublishFailedEventWhenSchedulingFails() {
        service().scheduleTeam(List.of(rudolph(55.0)));
        assertEquals(SchedulingEvent.EventType.FAILED, events.get(0).getType());
    }

    @Test
    void shouldReturnFailureForNullTeam() {
        assertFalse(service().scheduleTeam(null).isSuccess());
    }

    @Test
    void shouldRejectNullPositionAssigner() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReindeerSchedulerService(null, new SchedulingEventPublisher()));
    }
}
