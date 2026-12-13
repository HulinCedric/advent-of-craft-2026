package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulingResultTest {

    private final Reindeer dasher = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);

    @Test
    void shouldBeSuccessfulWhenCreatedWithSuccess() {
        assertTrue(SchedulingResult.success(List.of(dasher)).isSuccess());
    }

    @Test
    void shouldNotBeSuccessfulWhenCreatedWithFailure() {
        assertFalse(SchedulingResult.failure("boom").isSuccess());
    }

    @Test
    void shouldReturnErrorMessageWhenFailed() {
        assertEquals("boom", SchedulingResult.failure("boom").getErrorMessage());
    }

    @Test
    void shouldReturnFormationOrThrowWhenSuccessful() {
        assertEquals(List.of(dasher), SchedulingResult.success(List.of(dasher)).getFormationOrThrow());
    }

    @Test
    void shouldThrowFromGetFormationOrThrowWhenFailed() {
        SchedulingResult result = SchedulingResult.failure("boom");
        assertThrows(ReindeerSchedulingException.class, result::getFormationOrThrow);
    }

    @Test
    void shouldFormatSuccessToString() {
        assertEquals("SchedulingResult[SUCCESS, formation=1 reindeer]",
                SchedulingResult.success(List.of(dasher)).toString());
    }
}
