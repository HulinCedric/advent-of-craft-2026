package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ReindeerSchedulerTest {

    private fun fit(name: String, speed: Double) = Reindeer(name, speed, true)

    private fun unfit(name: String, speed: Double) = Reindeer(name, speed, false)

    private fun names(team: List<Reindeer>): List<String> = ReindeerScheduler.formation(team).map { it.name }

    @Test
    fun rudolphLeadsEvenWhenHeIsNotTheFastest() {
        assertEquals("Rudolph", names(listOf(fit("Comet", 44.1), fit("Rudolph", 30.0)))[0])
    }

    @Test
    fun theOthersFlyFastestFirst() {
        assertEquals(
            listOf("Rudolph", "Comet", "Dasher", "Vixen"),
            names(listOf(fit("Vixen", 39.8), fit("Rudolph", 55.0), fit("Comet", 44.1), fit("Dasher", 42.5))),
        )
    }

    @Test
    fun unfitReindeerStayInTheStable() {
        assertEquals(listOf("Rudolph", "Dasher"), names(listOf(fit("Rudolph", 55.0), unfit("Comet", 44.1), fit("Dasher", 42.5))))
    }

    @Test
    fun aTeamOfOneIsRefused() {
        val refusal = assertFailsWith<IllegalArgumentException> { ReindeerScheduler.formation(listOf(fit("Rudolph", 55.0))) }
        assertEquals("Team size must be 2-9, got: 1", refusal.message)
    }

    @Test
    fun aTeamOfTenIsRefused() {
        val team = ReindeerScheduler.STANDARD_TEAM + fit("Olive", 38.0)
        val refusal = assertFailsWith<IllegalArgumentException> { ReindeerScheduler.formation(team) }
        assertEquals("Team size must be 2-9, got: 10", refusal.message)
    }

    @Test
    fun aTeamNeedsTwoFitReindeer() {
        val refusal = assertFailsWith<IllegalArgumentException> {
            ReindeerScheduler.formation(listOf(fit("Rudolph", 55.0), unfit("Comet", 44.1)))
        }
        assertEquals("Not enough fit reindeer for duty, got: 1", refusal.message)
    }
}
