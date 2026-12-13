package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ReindeerFactoryTest {

    @Test
    fun shouldCreateStandardTeamOfNine() {
        assertEquals(9, ReindeerFactory.createStandardTeam().size)
    }

    @Test
    fun shouldCreateStandardTeamWithRudolph() {
        val team = ReindeerFactory.createStandardTeam()
        assertTrue(team.any { it.name == "Rudolph" })
    }

    @Test
    fun shouldCreateUnmodifiableStandardTeam() {
        val team = ReindeerFactory.createStandardTeam()
        assertFailsWith<UnsupportedOperationException> { (team as MutableList<Reindeer>).add(team[0]) }
    }
}
