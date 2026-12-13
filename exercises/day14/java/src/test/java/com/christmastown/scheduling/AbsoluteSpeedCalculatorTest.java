package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AbsoluteSpeedCalculatorTest {

    @Test
    void shouldReturnSameInstanceEveryTime() {
        assertSame(AbsoluteSpeedCalculator.getInstance(), AbsoluteSpeedCalculator.getInstance());
    }

    @Test
    void shouldReturnSpeedRatingAsEffectiveSpeed() {
        Reindeer dasher = new ReindeerImpl("R-001", "Dasher", 42.5, false, true);
        assertEquals(42.5, AbsoluteSpeedCalculator.getInstance().calculateEffectiveSpeed(dasher));
    }

    @Test
    void shouldSortFastestFirstWithComparator() {
        Reindeer vixen = new ReindeerImpl("R-001", "Vixen", 39.8, false, true);
        Reindeer comet = new ReindeerImpl("R-002", "Comet", 44.1, false, true);
        List<Reindeer> reindeer = new ArrayList<>(List.of(vixen, comet));

        reindeer.sort(AbsoluteSpeedCalculator.getInstance().toComparator());

        assertEquals(List.of(comet, vixen), reindeer);
    }
}
