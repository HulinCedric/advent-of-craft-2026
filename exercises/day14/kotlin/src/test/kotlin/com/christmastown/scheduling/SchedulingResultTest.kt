package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SchedulingResultTest {

    private val dasher: Reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)

    @Test
    fun shouldBeSuccessfulWhenCreatedWithSuccess() {
        assertTrue(SchedulingResult.success(listOf(dasher)).isSuccess)
    }

    @Test
    fun shouldNotBeSuccessfulWhenCreatedWithFailure() {
        assertFalse(SchedulingResult.failure("boom").isSuccess)
    }

    @Test
    fun shouldReturnErrorMessageWhenFailed() {
        assertEquals("boom", SchedulingResult.failure("boom").errorMessage)
    }

    @Test
    fun shouldReturnFormationOrThrowWhenSuccessful() {
        assertEquals(listOf(dasher), SchedulingResult.success(listOf(dasher)).getFormationOrThrow())
    }

    @Test
    fun shouldThrowFromGetFormationOrThrowWhenFailed() {
        val result = SchedulingResult.failure("boom")
        assertFailsWith<ReindeerSchedulingException> { result.getFormationOrThrow() }
    }

    @Test
    fun shouldFormatSuccessToString() {
        assertEquals(
            "SchedulingResult[SUCCESS, formation=1 reindeer]",
            SchedulingResult.success(listOf(dasher)).toString(),
        )
    }
}
