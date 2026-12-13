package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReindeerSchedulerServiceTest {

    private val events = mutableListOf<SchedulingEvent>()

    private fun service(): ReindeerSchedulerService {
        val publisher = SchedulingEventPublisher()
        publisher.registerListener { events.add(it) }
        return ReindeerSchedulerService(DefaultSleighPositionAssigner(), publisher)
    }

    private fun reindeer(name: String, speed: Double): Reindeer =
        ReindeerBuilder.aReindeer().withIdentifier("R-$name").withName(name).withSpeedRating(speed).build()

    private fun rudolph(speed: Double): Reindeer =
        ReindeerBuilder.aReindeer().withIdentifier("R-Rudolph").withName("Rudolph")
            .withSpeedRating(speed).asLeadReindeer().build()

    private fun unfit(name: String, speed: Double): Reindeer =
        ReindeerBuilder.aReindeer().withIdentifier("R-$name").withName(name)
            .withSpeedRating(speed).unfitForDuty().build()

    private fun names(result: SchedulingResult): List<String> = result.formation.map { it.name }

    @Test
    fun shouldPlaceRudolphInLeadEvenWhenHeIsNotTheFastest() {
        val result = service().scheduleTeam(listOf(reindeer("Comet", 44.1), rudolph(30.0)))
        assertEquals("Rudolph", names(result)[0])
    }

    @Test
    fun shouldPlaceTheOthersFastestFirst() {
        val result = service().scheduleTeam(
            listOf(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)),
        )
        assertEquals(listOf("Rudolph", "Comet", "Dasher", "Vixen"), names(result))
    }

    @Test
    fun shouldLeaveUnfitReindeerOutOfTheFormation() {
        val result = service().scheduleTeam(listOf(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)))
        assertEquals(listOf("Rudolph", "Dasher"), names(result))
    }

    @Test
    fun shouldRefuseATeamOfOne() {
        val result = service().scheduleTeam(listOf(rudolph(55.0)))
        assertFalse(result.isSuccess)
    }

    @Test
    fun shouldRefuseATeamOfTen() {
        val team = ReindeerFactory.createStandardTeam() + reindeer("Olive", 38.0)
        assertFalse(service().scheduleTeam(team).isSuccess)
    }

    @Test
    fun shouldRefuseATeamWithFewerThanTwoFitReindeer() {
        val result = service().scheduleTeam(listOf(rudolph(55.0), unfit("Comet", 44.1)))
        assertFalse(result.isSuccess)
    }

    @Test
    fun shouldScheduleStandardTeamSuccessfully() {
        assertTrue(service().scheduleStandardTeam().isSuccess)
    }

    @Test
    fun shouldScheduleStandardTeamOfNine() {
        assertEquals(9, service().scheduleStandardTeam().formation.size)
    }

    @Test
    fun shouldReturnErrorMessageWhenTeamIsTooSmall() {
        val result = service().scheduleTeam(listOf(rudolph(55.0)))
        assertEquals("Team size must be between 2 and 9, got: 1", result.errorMessage)
    }

    @Test
    fun shouldPublishSuccessEventWhenSchedulingSucceeds() {
        service().scheduleStandardTeam()
        assertEquals(SchedulingEvent.EventType.SUCCESS, events[0].type)
    }

    @Test
    fun shouldPublishFailedEventWhenSchedulingFails() {
        service().scheduleTeam(listOf(rudolph(55.0)))
        assertEquals(SchedulingEvent.EventType.FAILED, events[0].type)
    }

    @Test
    fun shouldReturnFailureForNullTeam() {
        assertFalse(service().scheduleTeam(null).isSuccess)
    }

    @Test
    fun shouldRejectNullPositionAssigner() {
        assertFailsWith<IllegalArgumentException> { ReindeerSchedulerService(null, SchedulingEventPublisher()) }
    }
}
