package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ReindeerBuilderTest {

    @Test
    fun shouldBuildReindeerWithIdentifier() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
        assertEquals("R-001", reindeer.identifier)
    }

    @Test
    fun shouldBuildReindeerWithName() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
        assertEquals("Dasher", reindeer.name)
    }

    @Test
    fun shouldBuildReindeerWithSpeedRating() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
        assertEquals(42.5, reindeer.speedRating)
    }

    @Test
    fun shouldNotBeLeadReindeerByDefault() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
        assertFalse(reindeer.isLeadReindeer)
    }

    @Test
    fun shouldMarkAsLeadReindeer() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Rudolph").withSpeedRating(55.0).asLeadReindeer().build()
        assertTrue(reindeer.isLeadReindeer)
    }

    @Test
    fun shouldMarkAsUnfitForDuty() {
        val reindeer = ReindeerBuilder.aReindeer()
            .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).unfitForDuty().build()
        assertFalse(reindeer.isFitForDuty)
    }

    @Test
    fun shouldReturnSameBuilderForChaining() {
        val builder = ReindeerBuilder.aReindeer()
        assertSame(builder, builder.withName("Dasher"))
    }

    @Test
    fun shouldWrapValidationErrorWhenNameIsMissing() {
        val builder = ReindeerBuilder.aReindeer().withIdentifier("R-001").withSpeedRating(42.5)
        assertFailsWith<ReindeerSchedulingException> { builder.build() }
    }
}
