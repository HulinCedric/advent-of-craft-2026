package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReindeerBuilderTest {

    @Test
    void shouldBuildReindeerWithIdentifier() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build();
        assertEquals("R-001", reindeer.getIdentifier());
    }

    @Test
    void shouldBuildReindeerWithName() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build();
        assertEquals("Dasher", reindeer.getName());
    }

    @Test
    void shouldBuildReindeerWithSpeedRating() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build();
        assertEquals(42.5, reindeer.getSpeedRating());
    }

    @Test
    void shouldNotBeLeadReindeerByDefault() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build();
        assertFalse(reindeer.isLeadReindeer());
    }

    @Test
    void shouldMarkAsLeadReindeer() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Rudolph").withSpeedRating(55.0).asLeadReindeer().build();
        assertTrue(reindeer.isLeadReindeer());
    }

    @Test
    void shouldMarkAsUnfitForDuty() {
        Reindeer reindeer = ReindeerBuilder.aReindeer()
                .withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).unfitForDuty().build();
        assertFalse(reindeer.isFitForDuty());
    }

    @Test
    void shouldReturnSameBuilderForChaining() {
        ReindeerBuilder builder = ReindeerBuilder.aReindeer();
        assertEquals(builder, builder.withName("Dasher"));
    }

    @Test
    void shouldWrapValidationErrorWhenNameIsMissing() {
        ReindeerBuilder builder = ReindeerBuilder.aReindeer().withIdentifier("R-001").withSpeedRating(42.5);
        assertThrows(ReindeerSchedulingException.class, builder::build);
    }
}
