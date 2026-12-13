package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReindeerImplTest {

    @Test
    fun shouldReturnIdentifier() {
        val reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        assertEquals("R-001", reindeer.identifier)
    }

    @Test
    fun shouldReturnName() {
        val reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        assertEquals("Dasher", reindeer.name)
    }

    @Test
    fun shouldReturnSpeedRating() {
        val reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        assertEquals(42.5, reindeer.speedRating)
    }

    @Test
    fun shouldReturnLeadReindeerFlag() {
        val reindeer = ReindeerImpl("R-001", "Rudolph", 55.0, true, true)
        assertTrue(reindeer.isLeadReindeer)
    }

    @Test
    fun shouldRejectBlankName() {
        assertFailsWith<IllegalArgumentException> { ReindeerImpl("R-001", "  ", 42.5, false, true) }
    }

    @Test
    fun shouldRejectZeroSpeed() {
        assertFailsWith<IllegalArgumentException> { ReindeerImpl("R-001", "Dasher", 0.0, false, true) }
    }

    @Test
    fun shouldBeEqualWhenIdentifiersAreEqual() {
        val first = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        val second = ReindeerImpl("R-001", "Dancer", 41.0, false, true)
        assertEquals(first, second)
    }

    @Test
    fun shouldNotBeEqualWhenIdentifiersDiffer() {
        val first = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        val second = ReindeerImpl("R-002", "Dasher", 42.5, false, true)
        assertNotEquals(first, second)
    }

    @Test
    fun shouldFormatToString() {
        val reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
        assertTrue(reindeer.toString().startsWith("Reindeer[id=R-001, name=Dasher"))
    }
}
