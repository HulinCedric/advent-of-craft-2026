package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReindeerFactoryTest {

    @Test
    void shouldCreateStandardTeamOfNine() {
        assertEquals(9, ReindeerFactory.createStandardTeam().size());
    }

    @Test
    void shouldCreateStandardTeamWithRudolph() {
        List<Reindeer> team = ReindeerFactory.createStandardTeam();
        assertTrue(team.stream().anyMatch(r -> r.getName().equals("Rudolph")));
    }

    @Test
    void shouldCreateUnmodifiableStandardTeam() {
        List<Reindeer> team = ReindeerFactory.createStandardTeam();
        assertThrows(UnsupportedOperationException.class, () -> team.add(team.get(0)));
    }
}
