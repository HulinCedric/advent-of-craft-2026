package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReindeerImplTest {

    @Test
    void shouldReturnIdentifier() {
        ReindeerImpl reindeer = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        assertEquals("R-001", reindeer.getIdentifier());
    }

    @Test
    void shouldReturnName() {
        ReindeerImpl reindeer = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        assertEquals("Dasher", reindeer.getName());
    }

    @Test
    void shouldReturnSpeedRating() {
        ReindeerImpl reindeer = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        assertEquals(42.5, reindeer.getSpeedRating());
    }

    @Test
    void shouldReturnLeadReindeerFlag() {
        ReindeerImpl reindeer = new ReindeerImpl("R-001", "Rudolph", 55.0, true, true);
        assertTrue(reindeer.isLeadReindeer());
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReindeerImpl("R-001", "  ", 42.5, false, true));
    }

    @Test
    void shouldRejectZeroSpeed() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReindeerImpl("R-001", "Dasher", 0, false, true));
    }

    @Test
    void shouldBeEqualWhenIdentifiersAreEqual() {
        ReindeerImpl first = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        ReindeerImpl second = new ReindeerImpl("R-001", "Dancer", 41.0, false, true);
        assertEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenIdentifiersDiffer() {
        ReindeerImpl first = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        ReindeerImpl second = new ReindeerImpl("R-002", "Dasher", 42.5, false, true);
        assertNotEquals(first, second);
    }

    @Test
    void shouldFormatToString() {
        ReindeerImpl reindeer = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        assertTrue(reindeer.toString().startsWith("Reindeer[id=R-001, name=Dasher"));
    }
}
