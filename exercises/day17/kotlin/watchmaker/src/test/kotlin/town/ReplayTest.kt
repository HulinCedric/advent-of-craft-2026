package town

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import town.archive.Report

class ReplayTest {
    private fun pumps(events: String, time: String) =
        Report.parse("2026-12-01 | PUMPS | 03:00:00 SHIFT Ivy, $events | $time").replay()

    @Test
    fun `operator sees the station on the board`() {
        assertEquals("RED@Ivy", pumps("03:04:00 TRIP PUMPS", "03:05:00"))
    }

    @Test
    fun `morning log at the pump house`() {
        assertEquals("YELLOW@Ivy", pumps("03:01:00 WATCH PUMPS, 03:01:12 WATCH PUMPS", "03:02:00"))
    }

    @Test
    fun `report is repeatable`() {
        val entry = Report.parse("2003-11-18 | MILL | 03:01:11 SHIFT Kit, 03:04:00 TRIP MILL | 03:10:00")
        assertEquals("RED@Kit", entry.replay())
        assertEquals("RED@Kit", entry.replay())
    }

    @Test
    fun `can look at a single station`() {
        assertEquals("DARK", pumps("03:04:00 TRIP MILL", "03:05:00"))
    }

    @Test
    fun `events after the snapshot are rejected`() {
        assertFailsWith<IllegalArgumentException> { pumps("03:04:00 TRIP MILL", "03:03:59") }
    }

    @Test
    fun `events cannot go backwards`() {
        assertFailsWith<IllegalArgumentException> { pumps("03:04:00 TRIP MILL, 03:01:00 ACK MILL", "03:05:00") }
    }
}
