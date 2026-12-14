package com.christmastown.sleighteam

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReindeerFitnessTest {
    private val fitness = ReindeerFitness(CLOCK)

    @Test
    fun `healthy reindeer can fly`() {
        assertTrue(fitness.canFly(Reindeer("Dasher", true, emptyList())))
    }

    @Test
    fun `sick reindeer cannot fly`() {
        assertFalse(fitness.canFly(Reindeer("Comet", false, emptyList())))
    }

    @Test
    fun `a reindeer that flew exactly 8 hours can fly`() {
        assertTrue(fitness.canFly(dasherFlying(Flight(NOW.minusHours(10), NOW.minusHours(2)))))
    }

    @Test
    fun `a reindeer that flew more than 8 hours must rest`() {
        assertFalse(fitness.canFly(dasherFlying(Flight(NOW.minusHours(11), NOW.minusHours(2)))))
    }

    @Test
    fun `minutes add up across flights`() {
        val longTour = Flight(NOW.minusHours(12), NOW.minusHours(12).plusMinutes(470))
        val shortHop = Flight(NOW.minusHours(2), NOW.minusHours(2).plusMinutes(50))

        assertFalse(fitness.canFly(dasherFlying(longTour, shortHop)))
    }

    @Test
    fun `only the part of a flight inside the last 24 hours counts`() {
        val lateLastNight = Flight(NOW.minusHours(26), NOW.minusHours(23))
        val thisMorning = Flight(NOW.minusHours(10), NOW.minusHours(10).plusMinutes(450))

        assertFalse(fitness.canFly(dasherFlying(lateLastNight, thisMorning)))
    }

    @Test
    fun `a flight that ended more than 24 hours ago does not count`() {
        assertTrue(fitness.canFly(dasherFlying(Flight(NOW.minusHours(40), NOW.minusHours(30)))))
    }

    private fun dasherFlying(vararg flights: Flight) = Reindeer("Dasher", true, flights.toList())
}
