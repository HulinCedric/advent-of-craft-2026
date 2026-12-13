package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class AbsoluteSpeedCalculatorTest {

    @Test
    fun shouldReturnSameInstanceEveryTime() {
        assertSame(AbsoluteSpeedCalculator.getInstance(), AbsoluteSpeedCalculator.getInstance())
    }

    @Test
    fun shouldReturnSpeedRatingAsEffectiveSpeed() {
        val dasher = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        assertEquals(42.5, AbsoluteSpeedCalculator.getInstance().calculateEffectiveSpeed(dasher))
    }

    @Test
    fun shouldSortFastestFirstWithComparator() {
        val vixen = ReindeerImpl("R-001", "Vixen", 39.8, false, true)
        val comet = ReindeerImpl("R-002", "Comet", 44.1, false, true)
        val reindeer = mutableListOf<Reindeer>(vixen, comet)
        reindeer.sortWith(AbsoluteSpeedCalculator.getInstance().toComparator())
        assertEquals(listOf<Reindeer>(comet, vixen), reindeer)
    }
}
