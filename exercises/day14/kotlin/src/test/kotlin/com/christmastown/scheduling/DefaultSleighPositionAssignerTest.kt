package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultSleighPositionAssignerTest {

    private val assigner = DefaultSleighPositionAssigner()

    private fun reindeer(name: String, speed: Double): Reindeer = ReindeerImpl("R-$name", name, speed, false, true)

    private fun rudolph(speed: Double): Reindeer = ReindeerImpl("R-Rudolph", "Rudolph", speed, true, true)

    private fun unfit(name: String, speed: Double): Reindeer = ReindeerImpl("R-$name", name, speed, false, false)

    private fun names(formation: List<Reindeer>): List<String> = formation.map { it.name }

    @Test
    fun shouldAssignRudolphToPositionZero() {
        val formation = assigner.assignPositions(listOf(reindeer("Comet", 44.1), rudolph(30.0)))
        assertEquals("Rudolph", formation[0].name)
    }

    @Test
    fun shouldAssignFastestReindeerFirst() {
        val formation = assigner.assignPositions(
            listOf(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)),
        )
        assertEquals(listOf("Rudolph", "Comet", "Dasher", "Vixen"), names(formation))
    }

    @Test
    fun shouldFilterOutUnfitReindeer() {
        val formation = assigner.assignPositions(listOf(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)))
        assertEquals(listOf("Rudolph", "Dasher"), names(formation))
    }

    @Test
    fun shouldThrowSleighCapacityExceptionForTeamOfOne() {
        assertFailsWith<SleighCapacityException> { assigner.assignPositions(listOf(rudolph(55.0))) }
    }

    @Test
    fun shouldThrowSleighCapacityExceptionForNullList() {
        assertFailsWith<SleighCapacityException> { assigner.assignPositions(null) }
    }

    @Test
    fun shouldThrowSleighCapacityExceptionWhenNotEnoughFitReindeer() {
        assertFailsWith<SleighCapacityException> {
            assigner.assignPositions(listOf(rudolph(55.0), unfit("Comet", 44.1)))
        }
    }

    @Test
    fun shouldReturnUnmodifiableFormation() {
        val formation = assigner.assignPositions(listOf(rudolph(55.0), reindeer("Comet", 44.1)))
        assertFailsWith<UnsupportedOperationException> {
            (formation as MutableList<Reindeer>).add(reindeer("Dasher", 42.5))
        }
    }

    @Test
    fun shouldUseInjectedSpeedCalculator() {
        val slowestFirst = DefaultSleighPositionAssigner { r -> -r.speedRating }
        val formation = slowestFirst.assignPositions(listOf(rudolph(55.0), reindeer("Comet", 44.1), reindeer("Vixen", 39.8)))
        assertEquals(listOf("Rudolph", "Vixen", "Comet"), names(formation))
    }

    @Test
    fun shouldRejectNullSpeedCalculator() {
        assertFailsWith<IllegalArgumentException> { DefaultSleighPositionAssigner(null) }
    }
}
